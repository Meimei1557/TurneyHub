package tourneyhub.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Penyimpanan password yang aman: PBKDF2-HMAC-SHA256 dengan salt acak per pengguna dan 120.000 putaran.
 * Format tersimpan: pbkdf2$putaran$salt$hash (Base64). Hash lama (SHA-256 polos 64 karakter) tetap bisa
 * diverifikasi, lalu otomatis diganti ke format baru saat pengguna berhasil login.
 */
public final class PasswordUtil {
    private static final String LEGACY_SALT = "TourneyHub::2026::";
    private static final int ITERATIONS = 120_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private PasswordUtil() { }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] h = pbkdf2(password.toCharArray(), salt, ITERATIONS);
        return "pbkdf2$" + ITERATIONS + "$" + Base64.getEncoder().encodeToString(salt)
                + "$" + Base64.getEncoder().encodeToString(h);
    }

    /** Memeriksa password terhadap hash tersimpan (format baru maupun lama). */
    public static boolean verify(String password, String stored) {
        if (password == null || stored == null) return false;
        if (stored.startsWith("pbkdf2$")) {
            String[] p = stored.split("\\$");
            if (p.length != 4) return false;
            try {
                int iter = Integer.parseInt(p[1]);
                byte[] salt = Base64.getDecoder().decode(p[2]);
                byte[] expected = Base64.getDecoder().decode(p[3]);
                return constantTimeEquals(pbkdf2(password.toCharArray(), salt, iter), expected);
            } catch (IllegalArgumentException ex) {
                return false;
            }
        }
        return constantTimeEquals(legacy(password).getBytes(StandardCharsets.UTF_8), stored.getBytes(StandardCharsets.UTF_8));
    }

    /** True bila hash masih format lama dan sebaiknya diperbarui. */
    public static boolean needsUpgrade(String stored) {
        return stored != null && !stored.startsWith("pbkdf2$");
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterations) {
        try {
            SecretKeyFactory f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return f.generateSecret(new PBEKeySpec(password, salt, iterations, 256)).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static String legacy(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest((LEGACY_SALT + password).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static boolean constantTimeEquals(byte[] a, byte[] b) {
        return MessageDigest.isEqual(a, b);
    }
}
