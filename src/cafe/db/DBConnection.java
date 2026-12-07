package cafe.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Koneksi JDBC ke MySQL. Sesuaikan USER/PASS dengan MySQL kamu. */
public class DBConnection {
    private static final String URL =
        "jdbc:mysql://localhost:3306/db_kafe?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta";
    private static final String USER = "root";
    private static final String PASS = "";

    public static Connection get() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
