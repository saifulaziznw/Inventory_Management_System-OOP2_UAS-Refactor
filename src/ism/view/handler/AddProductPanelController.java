package ism.view.handler;

import ism.controller.InventoryController;
import ism.model.Product;

import javax.swing.JOptionPane;
import javax.swing.JTextField;
import java.awt.Component;

/**
 * Bertanggung jawab HANYA untuk tab "ADD PRODUCT": memvalidasi input form,
 * menambahkan produk baru lewat {@link InventoryController}, dan
 * mengosongkan kembali form setelah selesai.
 *
 * Dipisah dari Mainpage supaya Mainpage tidak lagi merangkap tanggung jawab
 * mengurus validasi & logic tab ini (Single Responsibility Principle).
 */
public class AddProductPanelController {

    private final JTextField itemIdField;
    private final JTextField itemNameField;
    private final JTextField quantityField;
    private final JTextField priceField;
    private final JTextField mfdField;
    private final JTextField expdField;
    private final JTextField batchNoField;
    private final InventoryController inventoryController;
    private final Component dialogOwner;

    public AddProductPanelController(JTextField itemIdField, JTextField itemNameField,
                                      JTextField quantityField, JTextField priceField,
                                      JTextField mfdField, JTextField expdField, JTextField batchNoField,
                                      InventoryController inventoryController, Component dialogOwner) {
        this.itemIdField = itemIdField;
        this.itemNameField = itemNameField;
        this.quantityField = quantityField;
        this.priceField = priceField;
        this.mfdField = mfdField;
        this.expdField = expdField;
        this.batchNoField = batchNoField;
        this.inventoryController = inventoryController;
        this.dialogOwner = dialogOwner;
    }

    /** Validasi field lalu tambahkan produk baru. Dipanggil dari tombol ADD. */
    public void addProduct() {
        String itemId   = itemIdField.getText().trim();
        String itemName = itemNameField.getText().trim();
        String qtyStr    = quantityField.getText().trim();
        String priceStr  = priceField.getText().trim();
        String mfd       = mfdField.getText().trim();
        String exp        = expdField.getText().trim();
        String batchNo    = batchNoField.getText().trim();

        if (itemId.isEmpty() || itemName.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(dialogOwner, "Semua field wajib diisi.");
            return;
        }
        try {
            Product product = new Product(
                itemId, itemName,
                Integer.parseInt(qtyStr),
                Double.parseDouble(priceStr),
                mfd, exp, batchNo
            );
            String result = inventoryController.addProduct(product);
            if (result.equals("OK")) {
                JOptionPane.showMessageDialog(dialogOwner, "Product Successfully Added");
            } else {
                JOptionPane.showMessageDialog(dialogOwner, result);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(dialogOwner, "Quantity dan Price harus berupa angka.");
        }
    }

    /** Mengosongkan seluruh field form. Dipanggil dari tombol CLEAR. */
    public void clearFields() {
        itemIdField.setText("");
        itemNameField.setText("");
        quantityField.setText("");
        priceField.setText("");
        mfdField.setText("");
        expdField.setText("");
        batchNoField.setText("");
    }
}
