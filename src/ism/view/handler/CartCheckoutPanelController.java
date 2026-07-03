package ism.view.handler;

import ism.controller.BillingController;
import ism.model.CartItem;
import ism.model.Transaction;

import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.print.PrinterException;
import java.text.MessageFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Bertanggung jawab HANYA untuk alur tab "VIEW CART" -> "BILL": menampilkan
 * isi cart, memproses checkout item terpilih menjadi bill baru, dan mencetak
 * riwayat penjualan (invoice) pada tab Bill.
 *
 * Dipisah dari Mainpage supaya Mainpage tidak lagi merangkap tanggung jawab
 * mengurus logic tab ini (Single Responsibility Principle).
 */
public class CartCheckoutPanelController {

    private final JTable cartTable;
    private final JTextField cartTotalField;
    private final JTable billTable;
    private final JTextField billNoField;
    private final JTextField billDateField;
    private final JTextField billTotalField;
    private final JTabbedPane tabbedPane;
    private final int billTabIndex;
    private final BillingController billingController;

    public CartCheckoutPanelController(JTable cartTable, JTextField cartTotalField,
                                        JTable billTable, JTextField billNoField,
                                        JTextField billDateField, JTextField billTotalField,
                                        JTabbedPane tabbedPane, int billTabIndex,
                                        BillingController billingController) {
        this.cartTable = cartTable;
        this.cartTotalField = cartTotalField;
        this.billTable = billTable;
        this.billNoField = billNoField;
        this.billDateField = billDateField;
        this.billTotalField = billTotalField;
        this.tabbedPane = tabbedPane;
        this.billTabIndex = billTabIndex;
        this.billingController = billingController;
    }

    /** Tampilkan isi cart beserta totalnya. Dipanggil saat tab VIEW CART dibuka/direfresh. */
    public void refreshCartTable() {
        DefaultTableModel model = (DefaultTableModel) cartTable.getModel();
        model.setRowCount(0);

        List<CartItem> cartItems = billingController.getCart();
        for (CartItem item : cartItems) {
            model.addRow(new Object[]{
                item.getItemId(), item.getItemName(),
                item.getQuantity(), item.getPrice(), item.getTotalPrice()
            });
        }

        double total = cartItems.stream().mapToDouble(CartItem::getTotalPrice).sum();
        cartTotalField.setText(String.valueOf((int) total));
    }

    /**
     * Checkout item cart yang sedang dipilih menjadi bill baru (generate
     * nomor bill & tanggal), lalu pindah ke tab Bill. Dipanggil dari tombol
     * CHECKOUT.
     */
    public void checkoutSelected() {
        DefaultTableModel model = (DefaultTableModel) cartTable.getModel();
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(null, "Pilih item dari cart terlebih dahulu.");
            return;
        }

        Random r = new Random();
        String billNo = String.valueOf(r.nextInt(10000) + 1);
        String date   = new SimpleDateFormat("dd-MM-yyyy").format(new Date());
        billNoField.setText(billNo);
        billDateField.setText(date);

        String itemId   = model.getValueAt(selectedRow, 0).toString();
        String itemName = model.getValueAt(selectedRow, 1).toString();
        int    qty      = Integer.parseInt(model.getValueAt(selectedRow, 2).toString());
        double price    = Double.parseDouble(model.getValueAt(selectedRow, 3).toString());
        double total    = Double.parseDouble(model.getValueAt(selectedRow, 4).toString());

        CartItem item = new CartItem(itemId, itemName, qty, price);
        item.setTotalPrice(total);

        String result = billingController.checkout(item, billNo, date);
        if (result.equals("OK")) {
            JOptionPane.showMessageDialog(null, "Product Successfully Added to bill");
            tabbedPane.setSelectedIndex(billTabIndex);
        } else {
            JOptionPane.showMessageDialog(null, result);
        }
    }

    /**
     * Tampilkan seluruh riwayat penjualan pada tab Bill beserta totalnya,
     * lalu cetak sebagai invoice. Dipanggil dari tombol PRINT.
     */
    public void printSalesHistory() {
        DefaultTableModel model = (DefaultTableModel) billTable.getModel();
        model.setRowCount(0);

        List<Transaction> txList = billingController.getSalesHistory();
        for (Transaction tx : txList) {
            model.addRow(new Object[]{
                tx.getItemId(), tx.getItemName(), tx.getQuantity(),
                tx.getPrice(), tx.getTotalPrice(), tx.getBillNo(), tx.getDate()
            });
        }

        double total = txList.stream().mapToDouble(Transaction::getTotalPrice).sum();
        billTotalField.setText(String.valueOf((int) total));

        MessageFormat header = new MessageFormat("Invoice Print");
        MessageFormat footer = new MessageFormat("Page");
        try {
            billTable.print(JTable.PrintMode.FIT_WIDTH, header, footer);
        } catch (PrinterException ex) {
            Logger.getLogger(CartCheckoutPanelController.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
