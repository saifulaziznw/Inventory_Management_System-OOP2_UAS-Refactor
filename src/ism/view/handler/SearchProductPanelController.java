package ism.view.handler;

import ism.controller.BillingController;
import ism.controller.InventoryController;
import ism.model.CartItem;
import ism.model.Product;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.util.List;

/**
 * Bertanggung jawab HANYA untuk tab "SEARCH PRODUCT": mencari produk
 * berdasarkan ID, mengisi form dari baris tabel hasil pencarian yang
 * diklik, dan menambahkan produk terpilih ke cart.
 *
 * Dipisah dari Mainpage supaya Mainpage tidak lagi merangkap tanggung jawab
 * mengurus logic tab ini (Single Responsibility Principle).
 */
public class SearchProductPanelController {

    private final JTextField itemIdField;
    private final JTextField itemNameField;
    private final JTextField quantityField;
    private final JTextField priceField;
    private final JTextField totalPriceField;
    private final JTextField searchIdField;
    private final JTable resultTable;
    private final InventoryController inventoryController;
    private final BillingController billingController;
    private final Component dialogOwner;

    public SearchProductPanelController(JTextField itemIdField, JTextField itemNameField,
                                         JTextField quantityField, JTextField priceField,
                                         JTextField totalPriceField, JTextField searchIdField,
                                         JTable resultTable, InventoryController inventoryController,
                                         BillingController billingController, Component dialogOwner) {
        this.itemIdField = itemIdField;
        this.itemNameField = itemNameField;
        this.quantityField = quantityField;
        this.priceField = priceField;
        this.totalPriceField = totalPriceField;
        this.searchIdField = searchIdField;
        this.resultTable = resultTable;
        this.inventoryController = inventoryController;
        this.billingController = billingController;
        this.dialogOwner = dialogOwner;
    }

    /** Cari produk berdasarkan ID yang diketik di searchIdField. Dipanggil dari tombol SEARCH. */
    public void searchById() {
        itemIdField.setText("");
        itemNameField.setText("");
        quantityField.setText("");
        priceField.setText("");
        totalPriceField.setText("");

        String searchId = searchIdField.getText().trim();
        DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
        model.setRowCount(0);

        List<Product> results = inventoryController.searchById(searchId);
        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(dialogOwner, "Produk tidak ditemukan.");
            return;
        }
        for (Product p : results) {
            model.addRow(new Object[]{
                p.getItemId(), p.getItemName(), p.getQuantity(),
                p.getPrice(), p.getMfd(), p.getExpd(), p.getBatchNo()
            });
        }
    }

    /** Isi form dari baris hasil pencarian yang diklik. Dipanggil dari klik tabel hasil. */
    public void fillFromSelectedRow(int row) {
        if (row < 0) return;
        DefaultTableModel model = (DefaultTableModel) resultTable.getModel();
        itemIdField.setText(model.getValueAt(row, 0).toString());
        itemNameField.setText(model.getValueAt(row, 1).toString());
        quantityField.setText(model.getValueAt(row, 2).toString());
        priceField.setText(model.getValueAt(row, 3).toString());
    }

    /** Tambahkan produk yang ada di form ke cart. Dipanggil dari tombol ADD TO CART. */
    public void addSelectedToCart() {
        String itemId   = itemIdField.getText().trim();
        String itemName = itemNameField.getText().trim();
        String qtyStr    = quantityField.getText().trim();
        String priceStr  = priceField.getText().trim();

        if (itemId.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(dialogOwner, "Pilih produk dari tabel terlebih dahulu.");
            return;
        }
        try {
            int    qty   = Integer.parseInt(qtyStr);
            double price = Double.parseDouble(priceStr);
            double total = qty * price;
            totalPriceField.setText(String.valueOf((int) total));

            CartItem item = new CartItem(itemId, itemName, qty, price);
            String result = billingController.addToCart(item);
            if (result.equals("OK")) {
                JOptionPane.showMessageDialog(dialogOwner, "Product Successfully Added to cart");
            } else {
                JOptionPane.showMessageDialog(dialogOwner, result);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialogOwner, "Quantity dan Price harus berupa angka.");
        }
    }
}
