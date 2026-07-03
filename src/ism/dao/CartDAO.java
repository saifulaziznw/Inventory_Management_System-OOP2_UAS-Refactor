package ism.dao;

import ism.model.CartItem;
import ism.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO implements CRUDable<CartItem, String> {

    private final Connection conn;

    public CartDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean save(CartItem item) {
        String sql = "INSERT INTO cart(item_id,item_name,quantity,price,totprice) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getItemId());
            ps.setString(2, item.getItemName());
            ps.setInt(3, item.getQuantity());
            ps.setDouble(4, item.getPrice());
            ps.setDouble(5, item.getTotalPrice());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    @Override
    public CartItem findById(String itemId) {
        String sql = "SELECT * FROM cart WHERE item_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return null;
    }

    @Override
    public List<CartItem> findAll() {
        List<CartItem> list = new ArrayList<>();
        String sql = "SELECT * FROM cart";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return list;
    }

    @Override
    public boolean update(CartItem item) {
        String sql = "UPDATE cart SET item_name=?,quantity=?,price=?,totprice=? WHERE item_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getItemName());
            ps.setInt(2, item.getQuantity());
            ps.setDouble(3, item.getPrice());
            ps.setDouble(4, item.getTotalPrice());
            ps.setString(5, item.getItemId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    @Override
    public boolean delete(String itemId) {
        String sql = "DELETE FROM cart WHERE item_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    public boolean clearCart() {
        String sql = "DELETE FROM cart";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate(); return true;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    private CartItem map(ResultSet rs) throws SQLException {
        CartItem item = new CartItem();
        item.setItemId(rs.getString("item_id"));
        item.setItemName(rs.getString("item_name"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPrice(rs.getDouble("price"));
        item.setTotalPrice(rs.getDouble("totprice"));
        return item;
    }
}
