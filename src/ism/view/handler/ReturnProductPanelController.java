package ism.view.handler;

import ism.controller.BillingController;
import ism.controller.InventoryController;
import ism.model.Product;
import ism.model.Transaction;

import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.util.List;

/**
 * Bertanggung jawab HANYA untuk tab "RETURN PRODUCT": menampilkan detail
 * bill (seluruhnya atau berdasarkan nomor bill), mengisi form dari baris
 * yang diklik, dan memproses retur (mengurangi/menghapus baris transaksi
 * pada bill lalu mengembalikan stok ke inventory).
 *
 * Dipisah dari Mainpage supaya Mainpage tidak lagi merangkap tanggung jawab
 * mengurus logic tab ini (Single Responsibility Principle).
 */
public class ReturnProductPanelController {

    private final JTable billTable;
    private final JTextField billNoField;
    private final JTextField itemIdField;
    private final JTextField itemNameField;
    private final JTextField quantityField;
    private final JTextField priceField;
    private final JTextField totalPriceField;
    private final BillingController billingController;
    private final InventoryController inventoryController;
    private final Component dialogOwner;

    public ReturnProductPanelController(JTable billTable, JTextField billNoField,
                                         JTextField itemIdField, JTextField itemNameField,
                                         JTextField quantityField, JTextField priceField,
                                         JTextField totalPriceField,
                                         BillingController billingController,
                                         InventoryController inventoryController,
                                         Component dialogOwner) {
        this.billTable = billTable;
        this.billNoField = billNoField;
        this.itemIdField = itemIdField;
        this.itemNameField = itemNameField;
        this.quantityField = quantityField;
        this.priceField = priceField;
        this.totalPriceField = totalPriceField;
        this.billingController = billingController;
        this.inventoryController = inventoryController;
        this.dialogOwner = dialogOwner;
    }

    /**
     * Tampilkan detail bill sesuai isi billNoField. Kalau dikosongkan,
     * tampilkan SEMUA bill yang ada. Dipanggil dari tombol SEARCH dan
     * secara otomatis saat panel Return dibuka.
     */
    public void searchBill() {
        itemIdField.setText("");
        itemNameField.setText("");
        quantityField.setText("");
        priceField.setText("");
        totalPriceField.setText("");

        String billNo = billNoField.getText().trim();
        DefaultTableModel model = (DefaultTableModel) billTable.getModel();
        model.setRowCount(0);

        List<Transaction> txList = billNo.isEmpty()
                ? billingController.getSalesHistory()
                : billingController.getBillDetail(billNo);

        if (txList.isEmpty()) {
            JOptionPane.showMessageDialog(dialogOwner, "Tidak ada data bill.");
            return;
        }
        for (Transaction tx : txList) {
            model.addRow(new Object[]{
                tx.getBillNo(), tx.getItemId(), tx.getItemName(), tx.getQuantity(),
                tx.getPrice(), tx.getTotalPrice()
            });
        }
    }

    /** Isi form dari baris bill yang diklik. Dipanggil dari klik tabel bill. */
    public void fillFromSelectedRow(int row) {
        if (row < 0) return;
        DefaultTableModel model = (DefaultTableModel) billTable.getModel();
        billNoField.setText(model.getValueAt(row, 0).toString());
        itemIdField.setText(model.getValueAt(row, 1).toString());
        itemNameField.setText(model.getValueAt(row, 2).toString());
        quantityField.setText(model.getValueAt(row, 3).toString());
        priceField.setText(model.getValueAt(row, 4).toString());
        totalPriceField.setText(model.getValueAt(row, 5).toString());
    }

    /**
     * Proses retur untuk baris bill yang sedang dipilih: kurangi/hapus baris
     * transaksi pada bill, lalu kembalikan stok ke inventory. Dipanggil dari
     * tombol RETURN.
     */
    public void processReturn() {
        int selectedRow = billTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(dialogOwner, "Pilih item dari tabel retur.");
            return;
        }

        DefaultTableModel model = (DefaultTableModel) billTable.getModel();
        String billNo = model.getValueAt(selectedRow, 0).toString();
        String itemId = model.getValueAt(selectedRow, 1).toString();
        String qtyStr = quantityField.getText().trim();
        String priceStr = priceField.getText().trim();

        try {
            int    qty   = Integer.parseInt(qtyStr);
            double price = Double.parseDouble(priceStr);
            totalPriceField.setText(String.valueOf((int) (qty * price)));

            // 1. Hapus/kurangi baris transaksi pada bill
            String txResult = billingController.returnItem(billNo, itemId, qty);
            if (!txResult.equals("OK")) {
                JOptionPane.showMessageDialog(dialogOwner, txResult);
                return;
            }

            // 2. Tambah stok kembali ke inventory
            Product existing = inventoryController.getProductById(itemId);
            if (existing != null) {
                int newQty = existing.getQuantity() + qty;
                String result = inventoryController.updateStock(itemId, newQty);
                if (!result.equals("OK")) JOptionPane.showMessageDialog(dialogOwner, result);
            }

            JOptionPane.showMessageDialog(dialogOwner, "Retur berhasil diproses.");

            // Kosongkan filter bill number dulu, supaya refresh menampilkan
            // SEMUA bill yang tersisa.
            billNoField.setText("");
            searchBill();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialogOwner, "Quantity dan Price harus berupa angka.");
        }
    }
}
