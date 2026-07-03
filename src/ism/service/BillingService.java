package ism.service;

import ism.dao.CartDAO;
import ism.dao.ProductDAO;
import ism.dao.TransactionDAO;
import ism.exception.ProductNotFoundException;
import ism.model.CartItem;
import ism.model.Product;
import ism.model.Transaction;

import java.util.List;

public class BillingService {

    private final CartDAO        cartDAO;
    private final TransactionDAO txDAO;
    private final ProductDAO     productDAO;

    public BillingService(CartDAO cartDAO, TransactionDAO txDAO, ProductDAO productDAO) {
        this.cartDAO    = cartDAO;
        this.txDAO      = txDAO;
        this.productDAO = productDAO;
    }

    public boolean addToCart(CartItem item) {
        Product p = productDAO.findById(item.getItemId());
        if (p == null) throw new ProductNotFoundException(item.getItemId());
        if (p.getQuantity() < item.getQuantity())
            throw new IllegalArgumentException("Stok tidak cukup. Tersedia: " + p.getQuantity());
        return cartDAO.save(item);
    }

    public List<CartItem> getCart() { return cartDAO.findAll(); }

    public boolean removeFromCart(String itemId) { return cartDAO.delete(itemId); }

    /** Update data item pada cart (dipakai tombol Edit di Chart Details). */
    public boolean updateCartItem(CartItem item) { return cartDAO.update(item); }

    /**
     * Proses checkout satu item yang dipilih dari tabel cart.
     * Sesuai logika jButton23 (workWithDatabase) di Mainpage lama.
     */
    public boolean checkout(CartItem item, String billNo, String date) {
        // 1. Simpan ke billmain
        Transaction tx = new Transaction(
            item.getItemId(), item.getItemName(), item.getQuantity(),
            item.getPrice(), item.getTotalPrice(), billNo, date
        );
        txDAO.save(tx);

        // 2. Kurangi stok di addproduct
        Product p = productDAO.findById(item.getItemId());
        if (p != null) {
            int newQty = Math.max(0, p.getQuantity() - item.getQuantity());
            productDAO.updateStock(item.getItemId(), newQty);
        }

        // 3. Hapus item dari cart
        return cartDAO.delete(item.getItemId());
    }

    public List<Transaction> getSalesHistory()            { return txDAO.findAll(); }
    public List<Transaction> getBillDetail(String billNo) { return txDAO.findByBillNo(billNo); }

    /**
     * Proses retur produk dari sebuah bill.
     * - Jika returnQty == quantity pada baris transaksi -> baris dihapus total.
     * - Jika returnQty < quantity -> baris diupdate (quantity & total price dikurangi).
     * Stok inventory TIDAK diubah di sini; itu tetap tanggung jawab caller (Mainpage),
     * supaya BillingService hanya fokus pada data transaksi/bill.
     */
    public String returnItem(String billNo, String itemId, int returnQty) {
        Transaction target = null;
        for (Transaction t : txDAO.findByBillNo(billNo)) {
            if (t.getItemId().equals(itemId)) { target = t; break; }
        }
        if (target == null) return "Item " + itemId + " tidak ditemukan pada bill " + billNo + ".";
        if (returnQty <= 0 || returnQty > target.getQuantity())
            return "Jumlah retur tidak valid. Maksimal " + target.getQuantity() + ".";

        boolean ok;
        if (returnQty == target.getQuantity()) {
            ok = txDAO.deleteItem(billNo, itemId);
        } else {
            int newQty = target.getQuantity() - returnQty;
            target.setQuantity(newQty);
            target.setTotalPrice(newQty * target.getPrice());
            ok = txDAO.update(target);
        }
        return ok ? "OK" : "Gagal memproses retur di database.";
    }
}
