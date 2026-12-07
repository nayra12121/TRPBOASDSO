package cafe.dao;

import cafe.db.DBConnection;
import cafe.model.*;
import java.sql.*;

public class UserDAO {
    /** Mengembalikan Admin/Kasir sesuai role, atau null jika login gagal. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username=? AND password=SHA2(?,256)";
        try (Connection c = DBConnection.get(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                int id = rs.getInt("id");
                String nama = rs.getString("nama");
                return rs.getString("role").equals("ADMIN")
                    ? new Admin(id, username, nama) : new Kasir(id, username, nama);
            }
        }
    }
}
