package ism.view.handler;

import ism.controller.InventoryController;
import ism.model.Product;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;

/**
 * Bertanggung jawab HANYA untuk mengelola kolom "Action" (Edit/Hapus) pada
 * tabel Inventory di Mainpage: memasang kolom, menampilkan dialog edit, dan
 * memproses hapus data produk.
 *
 * Sebelumnya logic ini menyatu di dalam class Mainpage (bersama logic tab
 * lain seperti Cart, Outgoing Product, History, dsb) sehingga Mainpage
 * melanggar Single Responsibility Principle (SRP) - satu class punya banyak
 * alasan untuk berubah. Dengan dipisah ke sini, Mainpage (View) cukup
 * membuat instance class ini dan menyerahkan pengelolaan tab Inventory
 * sepenuhnya ke class ini.
 *
 * Class ini tetap "hanya" berbicara ke InventoryController (bukan langsung
 * ke DAO/Database), jadi alur MVC (View -> Controller -> Service -> DAO)
 * tetap terjaga.
 */
public class InventoryTableController {

    private final JTable table;
    private final InventoryController inventoryController;
    private final Component dialogOwner;
    private final Runnable onDataChanged; // dipanggil Mainpage untuk refresh tabel

    public InventoryTableController(JTable table,
                                     InventoryController inventoryController,
                                     Component dialogOwner,
                                     Runnable onDataChanged) {
        this.table = table;
        this.inventoryController = inventoryController;
        this.dialogOwner = dialogOwner;
        this.onDataChanged = onDataChanged;
        setupActionColumn();
    }

    /** Menambahkan kolom Action (Edit/Hapus) ke tabel Inventory. */
    private void setupActionColumn() {
        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"Item ID", "Item Name", "Quantity", "Price", "Mfd", "Expd", "Batch no.", "Action"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7; // hanya kolom Action yang bisa "diklik"
            }
        };
        table.setModel(model);
        table.getColumn("Action").setCellRenderer(new ActionButtonRenderer());
        table.getColumn("Action").setCellEditor(new ActionButtonEditor());
        table.getColumn("Action").setPreferredWidth(140);
        table.setRowHeight(32);
    }

    /** Refresh data tabel Inventory dari seluruh produk. Dipanggil dari Mainpage. */
    public void refresh() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        for (Product p : inventoryController.getAllProducts()) {
            model.addRow(new Object[]{
                p.getItemId(), p.getItemName(), p.getQuantity(),
                p.getPrice(), p.getMfd(), p.getExpd(), p.getBatchNo(), "Action"
            });
        }
    }

    /** Menampilkan dialog Edit untuk baris produk pada tab Inventory. */
    private void editRow(int row) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        if (row < 0 || row >= model.getRowCount()) return;

        String itemId = model.getValueAt(row, 0).toString();

        JTextField fName  = new JTextField(model.getValueAt(row, 1).toString());
        JTextField fQty   = new JTextField(model.getValueAt(row, 2).toString());
        JTextField fPrice = new JTextField(model.getValueAt(row, 3).toString());
        JTextField fMfd   = new JTextField(model.getValueAt(row, 4) == null ? "" : model.getValueAt(row, 4).toString());
        JTextField fExpd  = new JTextField(model.getValueAt(row, 5) == null ? "" : model.getValueAt(row, 5).toString());
        JTextField fBatch = new JTextField(model.getValueAt(row, 6) == null ? "" : model.getValueAt(row, 6).toString());

        JPanel panel = new JPanel(new GridLayout(0, 2, 5, 5));
        panel.add(new JLabel("Item Name:"));  panel.add(fName);
        panel.add(new JLabel("Quantity:"));   panel.add(fQty);
        panel.add(new JLabel("Price:"));      panel.add(fPrice);
        panel.add(new JLabel("Mfd:"));        panel.add(fMfd);
        panel.add(new JLabel("Expd:"));       panel.add(fExpd);
        panel.add(new JLabel("Batch no.:"));  panel.add(fBatch);

        int result = JOptionPane.showConfirmDialog(dialogOwner, panel, "Edit Produk - " + itemId,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                Product p = new Product(
                        itemId,
                        fName.getText().trim(),
                        Integer.parseInt(fQty.getText().trim()),
                        Double.parseDouble(fPrice.getText().trim()),
                        fMfd.getText().trim(),
                        fExpd.getText().trim(),
                        fBatch.getText().trim()
                );
                String response = inventoryController.updateProduct(p);
                if (response.equals("OK")) {
                    JOptionPane.showMessageDialog(dialogOwner, "Produk berhasil diupdate.");
                    onDataChanged.run();
                } else {
                    JOptionPane.showMessageDialog(dialogOwner, response);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialogOwner, "Quantity dan Price harus berupa angka.");
            }
        }
    }

    /** Menghapus data produk pada tab Inventory. */
    private void deleteRow(int row) {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        if (row < 0 || row >= model.getRowCount()) return;

        String itemId = model.getValueAt(row, 0).toString();
        int confirm = JOptionPane.showConfirmDialog(dialogOwner,
                "Yakin ingin menghapus produk \"" + itemId + "\"?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            String response = inventoryController.deleteProduct(itemId);
            if (response.equals("OK")) {
                JOptionPane.showMessageDialog(dialogOwner, "Produk berhasil dihapus.");
                onDataChanged.run();
            } else {
                JOptionPane.showMessageDialog(dialogOwner, response);
            }
        }
    }

    /** Renderer tombol Edit/Hapus untuk kolom Action. */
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

    /** Editor tombol Edit/Hapus untuk kolom Action. */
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
