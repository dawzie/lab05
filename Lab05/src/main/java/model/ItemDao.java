package model;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDao {
    private final String url;

    public ItemDao(String url) {
        this.url = url;
    }

    public void createTable() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS items ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name VARCHAR(100) NOT NULL, "
                + "price REAL NOT NULL CHECK (price > 0), "
                + "quantity INTEGER NOT NULL CHECK (quantity >= 0))";
        try (Connection con = DriverManager.getConnection(url);
             Statement st = con.createStatement()) {
            st.execute(sql);
        }
    }

    public List<Item> findAll() throws SQLException {
        List<Item> items = new ArrayList<>();
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement("SELECT id, name, price, quantity FROM items");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(new Item(rs.getInt("id"), rs.getString("name"),
                        rs.getDouble("price"), rs.getInt("quantity")));
            }
        }
        return items;
    }

    public void insert(Item item) throws SQLException {
        String sql = "INSERT INTO items (name, price, quantity) VALUES (?, ?, ?)";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setDouble(2, item.getPrice());
            ps.setInt(3, item.getQuantity());
            ps.executeUpdate();
        }
    }

    public void update(Item item) throws SQLException {
        String sql = "UPDATE items SET name = ?, price = ?, quantity = ? WHERE id = ?";
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setDouble(2, item.getPrice());
            ps.setInt(3, item.getQuantity());
            ps.setInt(4, item.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DriverManager.getConnection(url);
             PreparedStatement ps = con.prepareStatement("DELETE FROM items WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
