package ism.exception;

public class ProductNotFoundException extends InventoryException {
    public ProductNotFoundException(String itemId) {
        super("Produk dengan ID '" + itemId + "' tidak ditemukan.");
    }
}
