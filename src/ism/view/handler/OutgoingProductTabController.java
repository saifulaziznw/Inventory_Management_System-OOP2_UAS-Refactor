package ism.view.handler;

import ism.controller.BillingController;
import ism.model.CartItem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * Bertanggung jawab HANYA untuk tab "OUTGOING PRODUCT": membangun
 * panel/tabelnya, memproses seluruh isi cart sebagai barang keluar dari
 * gudang (checkout), dan me-refresh datanya.
 *
 * Dipisah dari Mainpage supaya Mainpage tidak lagi merangkap tanggung jawab
 * mengurus logic tab ini (Single Responsibility Principle).
 */
public class OutgoingProductTabController {

    private final JTabbedPane tabbedPane;
    private final int tabIndex;
    private final int backTabIndex;
    private final BillingController billingController;
    private final Component dialogOwner;
    /** Dipanggil setelah proses outgoing berhasil, supaya tab History ikut ter-refresh. */
    private final Runnable onProcessed;

    private JTable table;

    public OutgoingProductTabController(JTabbedPane tabbedPane, int tabIndex, int backTabIndex,
                                         JLabel sidebarLabel, BillingController billingController,
                                         Component dialogOwner, Runnable onProcessed) {
        this.tabbedPane = tabbedPane;
        this.tabIndex = tabIndex;
        this.backTabIndex = backTabIndex;
        this.billingController = billingController;
        this.dialogOwner = dialogOwner;
        this.onProcessed = onProcessed;

        sidebarLabel.setText("OUTGOING PRODUCT");
        tabbedPane.setComponentAt(tabIndex, buildPanel());
    }

    private JPanel buildPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(0, 138, 207));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("OUTGOING PRODUCT", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setOpaque(true);
        title.setBackground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(title, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"Item ID", "Item Name", "Quantity", "Price", "Total Price"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(model);
        table.setRowHeight(28);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton processBtn = new JButton("PROCESS");
        processBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        processBtn.addActionListener(e -> process());

        JButton refreshBtn = new JButton("REFRESH");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        refreshBtn.addActionListener(e -> refresh());

        JButton backBtn = new JButton("BACK");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        backBtn.addActionListener(e -> tabbedPane.setSelectedIndex(backTabIndex));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        bottom.setOpaque(false);
        bottom.add(refreshBtn);
        bottom.add(processBtn);
        bottom.add(backBtn);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    /** Refresh data tabel Outgoing Product dari isi cart. Dipanggil dari Mainpage. */
    public void refresh() {
        if (table == null) return;
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        List<CartItem> cartItems = billingController.getCart();
        for (CartItem item : cartItems) {
            model.addRow(new Object[]{
                item.getItemId(), item.getItemName(), item.getQuantity(),
                item.getPrice(), item.getTotalPrice()
            });
        }
    }

    /**
     * Memproses semua data chart sebagai barang keluar dari gudang: tampilkan
     * konfirmasi Yes/No, kalau Yes maka setiap item di-checkout (stok
     * berkurang, tercatat sebagai transaksi/bill, dan dihapus dari cart).
     */
    private void process() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        int rowCount = model.getRowCount();

        if (rowCount == 0) {
            JOptionPane.showMessageDialog(dialogOwner, "Tidak ada data chart untuk diproses.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(dialogOwner,
                "Konfirmasi outgoing product untuk " + rowCount + " item?\nBarang akan keluar dari gudang.",
                "Konfirmasi Outgoing Product", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        Random r = new Random();
        String billNo = String.valueOf(r.nextInt(10000) + 1);
        String date   = new SimpleDateFormat("dd-MM-yyyy").format(new Date());

        int successCount = 0;
        StringBuilder errors = new StringBuilder();

        for (int row = 0; row < rowCount; row++) {
            String itemId   = model.getValueAt(row, 0).toString();
            String itemName = model.getValueAt(row, 1).toString();
            int    qty      = Integer.parseInt(model.getValueAt(row, 2).toString());
            double price    = Double.parseDouble(model.getValueAt(row, 3).toString());
            double total    = Double.parseDouble(model.getValueAt(row, 4).toString());

            CartItem item = new CartItem(itemId, itemName, qty, price);
            item.setTotalPrice(total);

            String result = billingController.checkout(item, billNo, date);
            if (result.equals("OK")) {
                successCount++;
            } else {
                errors.append(itemId).append(": ").append(result).append("\n");
            }
        }

        refresh();
        if (onProcessed != null) onProcessed.run();

        if (errors.length() == 0) {
            JOptionPane.showMessageDialog(dialogOwner,
                    successCount + " item berhasil diproses sebagai outgoing product (Bill No: " + billNo + ").");
        } else {
            JOptionPane.showMessageDialog(dialogOwner,
                    successCount + " item berhasil diproses.\nGagal:\n" + errors);
        }
    }
}
