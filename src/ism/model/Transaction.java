package ism.model;

public class Transaction {
    private String itemId;
    private String itemName;
    private int    quantity;
    private double price;
    private double totalPrice;
    private String billNo;
    private String date;

    public Transaction() {}
    public Transaction(String itemId, String itemName, int quantity,
                       double price, double totalPrice, String billNo, String date) {
        this.itemId     = itemId;
        this.itemName   = itemName;
        this.quantity   = quantity;
        this.price      = price;
        this.totalPrice = totalPrice;
        this.billNo     = billNo;
        this.date       = date;
    }

    public String getItemId()     { return itemId; }
    public void   setItemId(String itemId)         { this.itemId = itemId; }
    public String getItemName()   { return itemName; }
    public void   setItemName(String itemName)     { this.itemName = itemName; }
    public int    getQuantity()   { return quantity; }
    public void   setQuantity(int quantity)        { this.quantity = quantity; }
    public double getPrice()      { return price; }
    public void   setPrice(double price)           { this.price = price; }
    public double getTotalPrice() { return totalPrice; }
    public void   setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public String getBillNo()     { return billNo; }
    public void   setBillNo(String billNo)         { this.billNo = billNo; }
    public String getDate()       { return date; }
    public void   setDate(String date)             { this.date = date; }
}
