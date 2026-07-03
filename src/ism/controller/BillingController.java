package ism.controller;

import ism.exception.InventoryException;
import ism.model.CartItem;
import ism.model.Transaction;
import ism.service.BillingService;

import java.util.ArrayList;
import java.util.List;

public class BillingController {
    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    public String addToCart(CartItem item) {
        try { billingService.addToCart(item); return "OK"; }
        catch (InventoryException | IllegalArgumentException e) { return e.getMessage(); }
    }

    public List<CartItem> getCart() {
        try { return billingService.getCart(); }
        catch (Exception e) { return new ArrayList<>(); }
    }

    public String removeFromCart(String itemId) {
        try { billingService.removeFromCart(itemId); return "OK"; }
        catch (Exception e) { return e.getMessage(); }
    }

    /** Update item cart — dipakai tombol Edit di tab Chart Details. */
    public String updateCartItem(CartItem item) {
        try { billingService.updateCartItem(item); return "OK"; }
        catch (Exception e) { return e.getMessage(); }
    }

    /** Checkout satu item — sesuai jButton23 di Mainpage lama */
    public String checkout(CartItem item, String billNo, String date) {
        try { billingService.checkout(item, billNo, date); return "OK"; }
        catch (Exception e) { return e.getMessage(); }
    }

    public List<Transaction> getSalesHistory() {
        try { return billingService.getSalesHistory(); }
        catch (Exception e) { return new ArrayList<>(); }
    }

    public List<Transaction> getBillDetail(String billNo) {
        try { return billingService.getBillDetail(billNo); }
        catch (Exception e) { return new ArrayList<>(); }
    }

    public String returnItem(String billNo, String itemId, int returnQty) {
        try { return billingService.returnItem(billNo, itemId, returnQty); }
        catch (Exception e) { return e.getMessage(); }
    }
}
