package tourneyhub.controller;

import java.util.HashMap;
import java.util.Map;
import tourneyhub.dao.UserDao;
import tourneyhub.model.User;
import tourneyhub.util.PasswordUtil;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;

/** Login, pendaftaran akun User, ganti password, dan pemeriksaan hak akses (Admin / User). */
public class AuthController {
    private final UserDao dao;
    private User current;

    /** Batas percobaan login salah sebelum akun dikunci sementara. */
    private static final int MAX_FAILS = 5;
    private static final long LOCK_MS = 60_000L;
    private final Map<String, int[]> fails = new HashMap<String, int[]>();      // username -> [jumlah gagal]
    private final Map<String, Long> lockedUntil = new HashMap<String, Long>();

    public AuthController(UserDao dao) { this.dao = dao; }

    public User current() { return current; }
    public boolean isAdmin() { return current != null && current.isAdmin(); }
    public void logout() { current = null; }

    public User login(String username, String password) throws ValidationException {
        String u = Validator.required(username, "Username");
        if (password == null || password.isEmpty()) throw new ValidationException("Password wajib diisi.");
        String key = u.toLowerCase();
        Long until = lockedUntil.get(key);
        if (until != null) {
            long left = (until - System.currentTimeMillis() + 999) / 1000;
            if (left > 0) {
                throw new ValidationException("Terlalu banyak percobaan gagal. Coba lagi dalam " + left + " detik.");
            }
            lockedUntil.remove(key);
            fails.remove(key);
        }
        User user = dao.findByUsername(u);
        // Pesan sama untuk username salah maupun password salah (tidak membocorkan akun yang ada).
        if (user == null || !PasswordUtil.verify(password, user.getPasswordHash())) {
            int[] n = fails.get(key);
            if (n == null) { n = new int[1]; fails.put(key, n); }
            n[0]++;
            if (n[0] >= MAX_FAILS) {
                lockedUntil.put(key, System.currentTimeMillis() + LOCK_MS);
                throw new ValidationException("Terlalu banyak percobaan gagal. Akun dikunci selama 60 detik.");
            }
            throw new ValidationException("Username atau password salah.");
        }
        fails.remove(key);
        if (PasswordUtil.needsUpgrade(user.getPasswordHash())) {   // naikkan hash lama ke PBKDF2
            user.setPasswordHash(PasswordUtil.hash(password));
            dao.update(user);
        }
        current = user;
        return user;
    }

    /** Pendaftaran akun baru: selalu berperan User. */
    public User register(String username, String fullName, String password, String confirm)
            throws ValidationException {
        String u = Validator.required(username, "Username");
        if (!u.matches("[A-Za-z0-9_.]{3,30}")) {
            throw new ValidationException("Username 3-30 karakter: huruf, angka, titik, atau garis bawah.");
        }
        String name = Validator.required(fullName, "Nama lengkap");
        if (name.length() > 100) throw new ValidationException("Nama lengkap maksimal 100 karakter.");
        checkPassword(password, u);
        if (!password.equals(confirm)) throw new ValidationException("Konfirmasi password tidak sama.");
        if (dao.findByUsername(u) != null) throw new ValidationException("Username \"" + u + "\" sudah dipakai.");
        User user = dao.insert(new User(0, u, PasswordUtil.hash(password), name, User.USER));
        current = user;
        return user;
    }

    public void changePassword(String oldPassword, String newPassword, String confirm) throws ValidationException {
        if (current == null) throw new ValidationException("Anda belum login.");
        if (!PasswordUtil.verify(oldPassword == null ? "" : oldPassword, current.getPasswordHash())) {
            throw new ValidationException("Password lama salah.");
        }
        checkPassword(newPassword, current.getUsername());
        if (newPassword.equals(oldPassword)) throw new ValidationException("Password baru harus berbeda dari yang lama.");
        if (!newPassword.equals(confirm)) throw new ValidationException("Konfirmasi password tidak sama.");
        current.setPasswordHash(PasswordUtil.hash(newPassword));
        dao.update(current);
    }

    /** Aturan password baru: minimal 8 karakter, ada huruf dan angka, tidak sama dengan username. */
    private static void checkPassword(String p, String username) throws ValidationException {
        if (p == null || p.length() < 8) throw new ValidationException("Password minimal 8 karakter.");
        if (p.length() > 64) throw new ValidationException("Password maksimal 64 karakter.");
        boolean letter = false, digit = false;
        for (char c : p.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        if (!letter || !digit) throw new ValidationException("Password harus berisi huruf dan angka.");
        if (username != null && p.equalsIgnoreCase(username)) {
            throw new ValidationException("Password tidak boleh sama dengan username.");
        }
    }

    /** Dipanggil controller sebelum aksi khusus Admin. */
    public void requireAdmin() throws ValidationException {
        if (!isAdmin()) throw new ValidationException("Aksi ini hanya untuk Admin.");
    }
}
