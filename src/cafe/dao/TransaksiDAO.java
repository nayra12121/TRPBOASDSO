package cafe.dao;

import cafe.db.DBConnection;
import cafe.model.*;
import java.sql.*;
import java.util.*;

public class TransaksiDAO {

    /** Simpan transaksi + detail + kurangi stok dalam satu transaksi database. */
    public int simpan(User kasir, List<CartItem> cart, Pembayaran p, double total, double bayar) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int trxId;
                String sql = "INSERT INTO transaksi (kasir_id,total,metode,bayar,kembalian) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, kasir.getId());
                    ps.setDouble(2, total);
                    ps.setString(3, p.getMetode());
                    ps.setDouble(4, bayar);
                    ps.setDouble(5, p.hitungKembalian(total, bayar));
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) { k.next(); trxId = k.getInt(1); }
                }
                for (CartItem ci : cart) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO detail_transaksi (transaksi_id,menu_id,jumlah,subtotal) VALUES (?,?,?,?)")) {
                        ps.setInt(1, trxId);
                        ps.setInt(2, ci.getMenu().getId());
                        ps.setInt(3, ci.getJumlah());
                        ps.setDouble(4, ci.getSubtotal());
                        ps.executeUpdate();
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "UPDATE menu SET stok=stok-? WHERE id=? AND stok>=?")) {
                        ps.setInt(1, ci.getJumlah());
                        ps.setInt(2, ci.getMenu().getId());
                        ps.setInt(3, ci.getJumlah());
                        if (ps.executeUpdate() == 0)
                            throw new SQLException("Stok tidak cukup untuk: " + ci.getMenu().getNama());
                    }
                }
                c.commit();
                return trxId;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Object[]> riwayat() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT t.id,t.tanggal,u.nama,t.metode,t.total,t.bayar,t.kembalian "
                   + "FROM transaksi t JOIN users u ON u.id=t.kasir_id ORDER BY t.id DESC";
        try (Connection c = DBConnection.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                rows.add(new Object[]{rs.getInt(1), rs.getTimestamp(2), rs.getString(3), rs.getString(4),
                                      rs.getDouble(5), rs.getDouble(6), rs.getDouble(7)});
        }
        return rows;
    }

    /** @return {jumlah transaksi hari ini, pendapatan hari ini} */
    public double[] ringkasanHariIni() throws SQLException {
        String sql = "SELECT COUNT(*), COALESCE(SUM(total),0) FROM transaksi WHERE DATE(tanggal)=CURDATE()";
        try (Connection c = DBConnection.get(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return new double[]{rs.getInt(1), rs.getDouble(2)};
        }
    }
}
