package cafe.dao;

import cafe.db.DBConnection;
import cafe.model.*;
import java.sql.*;
import java.util.*;

public class MenuDAO {
    private ItemMenu map(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        double harga = rs.getDouble("harga");
        int stok = rs.getInt("stok");
        String varian = rs.getString("varian");
        return rs.getString("kategori").equals("MAKANAN")
            ? new Makanan(id, nama, harga, stok, varian)
            : new Minuman(id, nama, harga, stok, varian);
    }

    // READ
    public List<ItemMenu> getAll() throws SQLException {
        List<ItemMenu> list = new ArrayList<>();
        try (Connection c = DBConnection.get(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM menu ORDER BY kategori, nama")) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    // CREATE
    public void insert(ItemMenu m) throws SQLException {
        String sql = "INSERT INTO menu (nama,kategori,harga,stok,varian) VALUES (?,?,?,?,?)";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getKategori());
            ps.setDouble(3, m.getHarga());
            ps.setInt(4, m.getStok());
            ps.setString(5, m.getVarian());
            ps.executeUpdate();
        }
    }

    // UPDATE
    public void update(ItemMenu m) throws SQLException {
        String sql = "UPDATE menu SET nama=?,kategori=?,harga=?,stok=?,varian=? WHERE id=?";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setString(2, m.getKategori());
            ps.setDouble(3, m.getHarga());
            ps.setInt(4, m.getStok());
            ps.setString(5, m.getVarian());
            ps.setInt(6, m.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement("DELETE FROM menu WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public int count() throws SQLException {
        try (Connection c = DBConnection.get(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM menu")) {
            rs.next(); return rs.getInt(1);
        }
    }
}
