package kopmaku;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Koneksi ke MySQL/MariaDB (XAMPP) dan pembantu query.
 * Ubah HOST / PORT / USER / PASS di bawah bila pengaturan XAMPP kamu berbeda.
 * Bawaan XAMPP: user "root" dengan password kosong.
 */
final class Db {
    private Db() {}

    static final String HOST = "localhost";
    static final String PORT = "3306";
    static final String NAME = "kopmaku";
    static final String USER = "root";
    static final String PASS = "";

    private static final String OPTS = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=utf8";

    @FunctionalInterface
    interface RowMapper<T> { T map(ResultSet r) throws SQLException; }

    static Connection conn;

    private static String url(String db) { return "jdbc:mysql://" + HOST + ":" + PORT + "/" + db + OPTS; }

    static synchronized Connection get() {
        try {
            if (conn == null || conn.isClosed() || !conn.isValid(2))
                conn = DriverManager.getConnection(url(NAME), USER, PASS);
            return conn;
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /** Membuat database + tabel bila belum ada, lalu mengisi data contoh bila masih kosong. */
    static void init() {
        try (Connection c = DriverManager.getConnection(url(""), USER, PASS); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + NAME + " CHARACTER SET utf8mb4");
        } catch (SQLException e) {
            throw new DbException(e);
        }
        for (String s : Schema.split(Schema.DDL)) exec(s);
        boolean kosong = query("SELECT COUNT(*) FROM anggota", r -> r.getInt(1)).get(0) == 0
                && query("SELECT COUNT(*) FROM produk", r -> r.getInt(1)).get(0) == 0;
        if (kosong) for (String s : Schema.split(Schema.SEED)) exec(s);
    }

    static <T> List<T> query(String sql, RowMapper<T> m, Object... p) {
        try (PreparedStatement ps = get().prepareStatement(sql)) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> out = new ArrayList<>();
                while (rs.next()) out.add(m.map(rs));
                return out;
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    static int exec(String sql, Object... p) {
        try (PreparedStatement ps = get().prepareStatement(sql)) {
            bind(ps, p);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    private static void bind(PreparedStatement ps, Object[] p) throws SQLException {
        for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
    }
}
