package tourneyhub.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Konfigurasi koneksi MySQL. Nilai bawaan cocok untuk XAMPP/Laragon
 * (root tanpa password). Ubah lewat file db.properties di folder proyek.
 */
public final class DbConfig {
    public static String host = "localhost";
    public static String port = "3306";
    public static String user = "root";
    public static String password = "";
    public static String database = "tourneyhub";
    /** "mysql" atau "mariadb"; otomatis dideteksi dari driver yang ada di classpath. */
    public static String scheme = detectScheme();
    public static String extraParams = null;

    static {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream("db.properties")) {
            p.load(in);
            host = p.getProperty("host", host).trim();
            port = p.getProperty("port", port).trim();
            user = p.getProperty("user", user).trim();
            password = p.getProperty("password", password);
            database = p.getProperty("database", database).trim();
            scheme = p.getProperty("scheme", scheme == null ? "mysql" : scheme).trim();
            extraParams = p.getProperty("params", null);
        } catch (IOException ignored) {
            // file opsional: pakai nilai bawaan
        }
    }

    private DbConfig() { }

    private static String detectScheme() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return "mysql";
        } catch (ClassNotFoundException e1) {
            try {
                Class.forName("org.mariadb.jdbc.Driver");
                return "mariadb";
            } catch (ClassNotFoundException e2) {
                return null;
            }
        }
    }

    public static boolean hasDriver() { return scheme != null; }

    private static String params() {
        if (extraParams != null) return extraParams;
        if ("mysql".equals(scheme)) {
            return "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8";
        }
        return "useUnicode=true&characterEncoding=UTF-8";
    }

    /** URL ke server (tanpa memilih database), dipakai untuk membuat database pertama kali. */
    public static String serverUrl() {
        return "jdbc:" + scheme + "://" + host + ":" + port + "/?" + params();
    }

    public static String databaseUrl() {
        return "jdbc:" + scheme + "://" + host + ":" + port + "/" + database + "?" + params();
    }
}
