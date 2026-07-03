package ism.dao;

import ism.model.Product;
import ism.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO implements CRUDable<Product, String> {

    private final Connection conn;

    public ProductDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean save(Product p) {
        String sql = "INSERT INTO addproduct(item_id,item_name,quantity,price,mfd,expd,batch_no) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getItemId());
            ps.setString(2, p.getItemName());
            ps.setInt(3, p.getQuantity());
            ps.setDouble(4, p.getPrice());
            ps.setString(5, p.getMfd());
            ps.setString(6, p.getExpd());
            ps.setString(7, p.getBatchNo());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    @Override
    public Product findById(String itemId) {
        String sql = "SELECT * FROM addproduct WHERE item_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return null;
    }

    @Override
    public List<Product> findAll() {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT * FROM addproduct";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return list;
    }

    @Override
    public boolean update(Product p) {
        String sql = "UPDATE addproduct SET item_name=?,quantity=?,price=?,mfd=?,expd=?,batch_no=? WHERE item_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getItemName());
            ps.setInt(2, p.getQuantity());
            ps.setDouble(3, p.getPrice());
            ps.setString(4, p.getMfd());
            ps.setString(5, p.getExpd());
            ps.setString(6, p.getBatchNo());
            ps.setString(7, p.getItemId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    @Override
    public boolean delete(String itemId) {
        String sql = "DELETE FROM addproduct WHERE item_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    public boolean updateStock(String itemId, int newQty) {
        String sql = "UPDATE addproduct SET quantity=? WHERE item_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newQty);
            ps.setString(2, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    private Product map(ResultSet rs) throws SQLException {
        return new Product(
            rs.getString("item_id"), rs.getString("item_name"),
            rs.getInt("quantity"),   rs.getDouble("price"),
            rs.getString("mfd"),     rs.getString("expd"),
            rs.getString("batch_no")
        );
    }
}
