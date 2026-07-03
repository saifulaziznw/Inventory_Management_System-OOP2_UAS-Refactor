package ism.view.handler;

import ism.controller.BillingController;
import ism.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Bertanggung jawab HANYA untuk tab "HISTORY": membangun panel/tabelnya dan
 * me-refresh datanya dari seluruh riwayat transaksi (produk yang sudah
 * diproses sebagai outgoing product).
 *
 * Dipisah dari Mainpage supaya Mainpage tidak lagi merangkap tanggung jawab
 * mengurus logic tab ini (Single Responsibility Principle).
 */
public class HistoryTabController {

    private final JTabbedPane tabbedPane;
    private final int tabIndex;
    private final int backTabIndex;
    private final BillingController billingController;

    private JTable table;

    public HistoryTabController(JTabbedPane tabbedPane, int tabIndex, int backTabIndex,
                                 JLabel sidebarLabel, BillingController billingController) {
        this.tabbedPane = tabbedPane;
        this.tabIndex = tabIndex;
        this.backTabIndex = backTabIndex;
        this.billingController = billingController;

        sidebarLabel.setText("HISTORY");
        tabbedPane.setComponentAt(tabIndex, buildPanel());
    }

    private JPanel buildPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(0, 138, 207));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JLabel title = new JLabel("HISTORY", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setOpaque(true);
        title.setBackground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(title, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
            new Object[][]{},
            new String[]{"Bill No", "Item ID", "Item Name", "Quantity", "Price", "Total Price", "Date"}
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // History bersifat read-only
            }
        };
        table = new JTable(model);
        table.setRowHeight(28);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("REFRESH");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        refreshBtn.addActionListener(e -> refresh());

        JButton backBtn = new JButton("BACK");
        backBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        backBtn.addActionListener(e -> tabbedPane.setSelectedIndex(backTabIndex));

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        bottom.setOpaque(false);
        bottom.add(refreshBtn);
        bottom.add(backBtn);
        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    /** Refresh data tabel History dari seluruh riwayat transaksi. Dipanggil dari Mainpage. */
    public void refresh() {
        if (table == null) return;
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        List<Transaction> txList = billingController.getSalesHistory();
        for (Transaction tx : txList) {
            model.addRow(new Object[]{
                tx.getBillNo(), tx.getItemId(), tx.getItemName(),
                tx.getQuantity(), tx.getPrice(), tx.getTotalPrice(), tx.getDate()
            });
        }
    }
}
