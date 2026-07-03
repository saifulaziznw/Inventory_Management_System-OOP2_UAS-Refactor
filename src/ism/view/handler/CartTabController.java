package ism.view.handler;

import ism.controller.BillingController;
import ism.model.CartItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Bertanggung jawab HANYA untuk tab "CHART DETAILS" (isi cart hasil ADD TO
 * CART di menu Search Product): membangun panel/tabelnya, menampilkan
 * dialog edit, menghapus item dari cart, dan me-refresh datanya.
 *
 * Dipisah dari Mainpage supaya Mainpage tidak lagi merangkap tanggung jawab
 * mengurus logic tab ini (Single Responsibility Principle). Mainpage hanya
 * perlu membuat instance class ini sekali di konstruktor dan memanggil
 * {@link #refresh()} saat tab ini perlu ditampilkan ulang.
 */
public class CartTabController {

    private final JTabbedPane tabbedPane;
    private final int tabIndex;
    private final int backTabIndex; // tab tujuan saat tombol BACK ditekan
    private final BillingController billingController;
    private final Component dialogOwner;

    private JTable table;

    public CartTabController(JTabbedPane tabbedPane, int tabIndex, int backTabIndex,
                              JLabel sidebarLabel, JButton viewChartButton,
                              BillingController billingController, Component dialogOwner) {
        this.tabbedPane = tabbedPane;
        this.tabIndex = tabIndex;
        this.backTabIndex = backTabIndex;
        this.billingController = billingController;
        this.dialogOwner = dialogOwner;

        sidebarLabel.setText("CHART DETAILS");
        viewChartButton.setText("VIEW CHART");
        tabbedPane.setComponentAt(tabIndex, buildPanel());
    }

    private JPanel buildPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(0, 138, 207));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("CHART DETAILS", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setOpaque(true);
        title.setBackground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(title, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"Item ID", "Item Name", "Quantity", "Price", "Total Price", "Action"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // hanya kolom Action
            }
        };
        table = new JTable(model);
        table.setRowHeight(32);
        table.getColumn("Action").setCellRenderer(new ActionButtonRenderer());
        table.getColumn("Action").setCellEditor(new ActionButtonEditor());
        table.getColumn("Action").setPreferredWidth(140);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton backBtn = new JButton("BACK");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        backBtn.addActionListener(e -> tabbedPane.setSelectedIndex(backTabIndex));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setOpaque(false);
        bottom.add(backBtn);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    /** Refresh data tabel Chart Details dari isi cart. Dipanggil dari Mainpage. */
    public void refresh() {
        if (table == null) return;
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        List<CartItem> cartItems = billingController.getCart();
        for (CartItem item : cartItems) {
            model.addRow(new Object[]{
                item.getItemId(), item.getItemName(), item.getQuantity(),
                item.getPrice(), item.getTotalPrice(), "Action"
            });
        }
    }

    private void editRow(int row) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        if (row < 0 || row >= model.getRowCount()) return;

        String itemId   = model.getValueAt(row, 0).toString();
        String itemName = model.getValueAt(row, 1).toString();

        JTextField fQty   = new JTextField(model.getValueAt(row, 2).toString());
        JTextField fPrice = new JTextField(model.getValueAt(row, 3).toString());

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Quantity:")); panel.add(fQty);
        panel.add(new JLabel("Price:"));    panel.add(fPrice);

        int result = JOptionPane.showConfirmDialog(dialogOwner, panel, "Edit Chart - " + itemId,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int    qty   = Integer.parseInt(fQty.getText().trim());
                double price = Double.parseDouble(fPrice.getText().trim());

                CartItem item = new CartItem(itemId, itemName, qty, price);
                String response = billingController.updateCartItem(item);
                if (response.equals("OK")) {
                    JOptionPane.showMessageDialog(dialogOwner, "Data chart berhasil diupdate.");
                    refresh();
                } else {
                    JOptionPane.showMessageDialog(dialogOwner, response);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogOwner, "Quantity dan Price harus berupa angka.");
            }
        }
    }

    private void deleteRow(int row) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        if (row < 0 || row >= model.getRowCount()) return;

        String itemId = model.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(dialogOwner,
                "Yakin ingin menghapus item \"" + itemId + "\" dari chart?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String response = billingController.removeFromCart(itemId);
            if (response.equals("OK")) {
                JOptionPane.showMessageDialog(dialogOwner, "Item berhasil dihapus dari chart.");
                refresh();
            } else {
                JOptionPane.showMessageDialog(dialogOwner, response);
            }
        }
    }

    private class ActionButtonRenderer extends JPanel implements TableCellRenderer {
        private final JButton editBtn = new JButton("Edit");
        private final JButton delBtn  = new JButton("Hapus");

        ActionButtonRenderer() {
            super(new FlowLayout(FlowLayout.CENTER, 4, 2));
            editBtn.setMargin(new Insets(1, 6, 1, 6));
            delBtn.setMargin(new Insets(1, 6, 1, 6));
            add(editBtn);
            add(delBtn);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            return this;
        }
    }

    private class ActionButtonEditor extends AbstractCellEditor implements TableCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        private final JButton editBtn = new JButton("Edit");
        private final JButton delBtn  = new JButton("Hapus");
        private int currentRow = -1;

        ActionButtonEditor() {
            editBtn.setMargin(new Insets(1, 6, 1, 6));
            delBtn.setMargin(new Insets(1, 6, 1, 6));
            panel.add(editBtn);
            panel.add(delBtn);

            editBtn.addActionListener(e -> {
                fireEditingStopped();
                editRow(currentRow);
            });
            delBtn.addActionListener(e -> {
                fireEditingStopped();
                deleteRow(currentRow);
            });
        }

        @Override
        public Object getCellEditorValue() {
            return "Action";
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            return panel;
        }
    }
}
