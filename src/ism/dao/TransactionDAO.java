package ism.dao;

import ism.model.Transaction;
import ism.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO implements CRUDable<Transaction, String> {

    private final Connection conn;

    public TransactionDAO() {
        this.conn = DatabaseConnection.getInstance().getConnection();
    }

    @Override
    public boolean save(Transaction tx) {
        String sql = "INSERT INTO billmain(item_id,item_name,quantity,price,totprice,bill_no,date) VALUES(?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tx.getItemId());
            ps.setString(2, tx.getItemName());
            ps.setInt(3, tx.getQuantity());
            ps.setDouble(4, tx.getPrice());
            ps.setDouble(5, tx.getTotalPrice());
            ps.setString(6, tx.getBillNo());
            ps.setString(7, tx.getDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    @Override
    public Transaction findById(String billNo) {
        String sql = "SELECT * FROM billmain WHERE bill_no=? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, billNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return map(rs);
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return null;
    }

    @Override
    public List<Transaction> findAll() {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT item_id,item_name,quantity,price,totprice,bill_no,date FROM billmain";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return list;
    }

    @Override
    public boolean update(Transaction tx) {
        String sql = "UPDATE billmain SET item_name=?,quantity=?,price=?,totprice=?,date=? WHERE bill_no=? AND item_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tx.getItemName()); ps.setInt(2, tx.getQuantity());
            ps.setDouble(3, tx.getPrice());    ps.setDouble(4, tx.getTotalPrice());
            ps.setString(5, tx.getDate());     ps.setString(6, tx.getBillNo());
            ps.setString(7, tx.getItemId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    @Override
    public boolean delete(String billNo) {
        String sql = "DELETE FROM billmain WHERE bill_no=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, billNo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    public boolean deleteItem(String billNo, String itemId) {
        String sql = "DELETE FROM billmain WHERE bill_no=? AND item_id=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, billNo);
            ps.setString(2, itemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { System.err.println(e.getMessage()); return false; }
    }

    public List<Transaction> findByBillNo(String billNo) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM billmain WHERE bill_no=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, billNo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { System.err.println(e.getMessage()); }
        return list;
    }

    private Transaction map(ResultSet rs) throws SQLException {
        return new Transaction(
            rs.getString("item_id"),   rs.getString("item_name"),
            rs.getInt("quantity"),     rs.getDouble("price"),
            rs.getDouble("totprice"),  rs.getString("bill_no"),
            rs.getString("date")
        );
    }
}
