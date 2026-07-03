package ism.controller;

import ism.exception.InventoryException;
import ism.model.Product;
import ism.service.InventoryService;
import ism.strategy.SearchByIdStrategy;
import ism.strategy.SearchByNameStrategy;

import java.util.ArrayList;
import java.util.List;

public class InventoryController {
    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    public String addProduct(Product product) {
        try { inventoryService.addProduct(product); return "OK"; }
        catch (Exception e) { return e.getMessage(); }
    }

    public List<Product> getAllProducts() {
        try { return inventoryService.getAllProducts(); }
        catch (Exception e) { return new ArrayList<>(); }
    }

    /** Pencarian by ID — sesuai jButton6 (search tab) */
    public List<Product> searchById(String itemId) {
        inventoryService.setSearchStrategy(new SearchByIdStrategy());
        return inventoryService.searchProduct(itemId);
    }

    /** Pencarian by Name */
    public List<Product> searchByName(String name) {
        inventoryService.setSearchStrategy(new SearchByNameStrategy());
        return inventoryService.searchProduct(name);
    }

    public Product getProductById(String itemId) {
        try { return inventoryService.getProductById(itemId); }
        catch (InventoryException e) { return null; }
    }

    public String updateStock(String itemId, int qty) {
        try { inventoryService.updateStock(itemId, qty); return "OK"; }
        catch (InventoryException e) { return e.getMessage(); }
    }

    /** Update data produk — dipakai oleh tombol Edit pada tab Inventory */
    public String updateProduct(Product product) {
        try { inventoryService.updateProduct(product); return "OK"; }
        catch (Exception e) { return e.getMessage(); }
    }

    /** Hapus data produk — dipakai oleh tombol Hapus pada tab Inventory */
    public String deleteProduct(String itemId) {
        try { inventoryService.deleteProduct(itemId); return "OK"; }
        catch (Exception e) { return e.getMessage(); }
    }
}
