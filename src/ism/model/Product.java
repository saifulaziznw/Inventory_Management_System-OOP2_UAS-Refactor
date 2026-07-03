package ism.model;

public class Product {
    private String itemId;
    private String itemName;
    private int    quantity;
    private double price;
    private String mfd;
    private String expd;
    private String batchNo;

    public Product() {}
    public Product(String itemId, String itemName, int quantity, double price,
                   String mfd, String expd, String batchNo) {
        this.itemId   = itemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.price    = price;
        this.mfd      = mfd;
        this.expd     = expd;
        this.batchNo  = batchNo;
    }

    // business methods
    public boolean isInStock()  { return quantity > 0; }
    public void reduceStock(int qty) {
        if (qty > quantity) throw new IllegalArgumentException("Stok tidak cukup. Tersedia: " + quantity);
        this.quantity -= qty;
    }

    public String getItemId()   { return itemId; }
    public void   setItemId(String itemId)     { this.itemId = itemId; }
    public String getItemName() { return itemName; }
    public void   setItemName(String itemName) { this.itemName = itemName; }
    public int    getQuantity() { return quantity; }
    public void   setQuantity(int quantity)    { this.quantity = quantity; }
    public double getPrice()    { return price; }
    public void   setPrice(double price)       { this.price = price; }
    public String getMfd()      { return mfd; }
    public void   setMfd(String mfd)           { this.mfd = mfd; }
    public String getExpd()     { return expd; }
    public void   setExpd(String expd)         { this.expd = expd; }
    public String getBatchNo()  { return batchNo; }
    public void   setBatchNo(String batchNo)   { this.batchNo = batchNo; }
}
