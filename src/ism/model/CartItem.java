package ism.model;

public class CartItem {
    private String itemId;
    private String itemName;
    private int    quantity;
    private double price;
    private double totalPrice;

    public CartItem() {}
    public CartItem(String itemId, String itemName, int quantity, double price) {
        this.itemId     = itemId;
        this.itemName   = itemName;
        this.quantity   = quantity;
        this.price      = price;
        this.totalPrice = quantity * price;
    }

    public double calculateTotal() { return quantity * price; }

    public String getItemId()     { return itemId; }
    public void   setItemId(String itemId)         { this.itemId = itemId; }
    public String getItemName()   { return itemName; }
    public void   setItemName(String itemName)     { this.itemName = itemName; }
    public int    getQuantity()   { return quantity; }
    public void   setQuantity(int quantity)        { this.quantity = quantity; this.totalPrice = calculateTotal(); }
    public double getPrice()      { return price; }
    public void   setPrice(double price)           { this.price = price; this.totalPrice = calculateTotal(); }
    public double getTotalPrice() { return totalPrice; }
    public void   setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
}
