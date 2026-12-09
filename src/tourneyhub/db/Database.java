package tourneyhub.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Koneksi database MariaDB/MySQL. Pengaturan dibaca dari file db.properties
 * (bawaan XAMPP: user root tanpa password). Database dan tabel dibuat otomatis.
 */
public final class Database {
    private static String host = "localhost", port = "3306", user = "root", password = "", name = "tourneyhub_futsal";
    private static Connection connection;
    private static boolean demoData = true;

    /** True bila db.properties berisi demo_data=true (atau -Dtourneyhub.demo=true): mengisi data contoh. */
    public static boolean isDemoData() { return demoData; }

    private Database() { }

    private static void loadConfig() {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException ex) {
            // pakai nilai bawaan
        }
        host = p.getProperty("host", host).trim();
        port = p.getProperty("port", port).trim();
        user = p.getProperty("user", user).trim();
        password = p.getProperty("password", password);
        name = p.getProperty("database", name).trim();
        // bawaan: data contoh DIISI (kecuali demo_data=false ditulis eksplisit)
        demoData = !"false".equalsIgnoreCase(p.getProperty("demo_data", "true").trim())
                || Boolean.getBoolean("tourneyhub.demo");
    }

    /** Membuat database + tabel bila belum ada. Dipanggil sekali saat aplikasi mulai. */
    public static void initialize() {
        loadConfig();
        String base = "jdbc:mariadb://" + host + ":" + port + "/";
        try (Connection c = DriverManager.getConnection(base, user, password);
             Statement st = c.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + name
                    + "` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        } catch (SQLException ex) {
            throw new DataAccessException("Tidak bisa terhubung ke MySQL (" + host + ":" + port
                    + ").\nPastikan MySQL di XAMPP sudah Start, lalu cek db.properties.\n" + ex.getMessage(), ex);
        }
        try (Statement st = get().createStatement()) {
            for (String sql : Schema.TABLES) st.executeUpdate(sql);
            for (String sql : Schema.UPGRADES) {
                try { st.executeUpdate(sql); } catch (SQLException ignored) { /* kolom sudah ada */ }
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Gagal membuat tabel: " + ex.getMessage(), ex);
        }
    }

    public static synchronized Connection get() {
        try {
            if (connection == null || connection.isClosed() || !connection.isValid(2)) {
                connection = DriverManager.getConnection("jdbc:mariadb://" + host + ":" + port + "/" + name
                        + "?characterEncoding=UTF-8", user, password);
            }
            return connection;
        } catch (SQLException ex) {
            throw new DataAccessException("Koneksi database terputus: " + ex.getMessage(), ex);
        }
    }
}
