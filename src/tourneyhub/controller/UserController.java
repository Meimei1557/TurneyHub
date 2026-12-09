package tourneyhub.controller;

import java.util.ArrayList;
import java.util.List;
import tourneyhub.dao.UserDao;
import tourneyhub.model.User;
import tourneyhub.util.PasswordUtil;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;

/** Kelola akun (khusus Admin): tambah, ubah peran, reset password, dan hapus. */
public class UserController {
    private final UserDao dao;
    private final AuthController auth;

    public UserController(UserDao dao, AuthController auth) {
        this.dao = dao;
        this.auth = auth;
    }

    public List<User> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<User> out = new ArrayList<User>();
        if (!auth.isAdmin()) return out; // User biasa tidak boleh melihat daftar akun
        for (User u : dao.findAll()) {
            if (k.isEmpty() || u.getUsername().toLowerCase().contains(k) || u.getFullName().toLowerCase().contains(k)
                    || u.getRole().toLowerCase().contains(k)) out.add(u);
        }
        return out;
    }

    public User find(int id) { return dao.findById(id); }

    public void create(String username, String fullName, String role, String password) throws ValidationException {
        auth.requireAdmin();
        User u = new User();
        fill(u, username, fullName, role, null);
        if (password == null || password.length() < 6) throw new ValidationException("Password minimal 6 karakter.");
        u.setPasswordHash(PasswordUtil.hash(password));
        dao.insert(u);
    }

    /** Password boleh dikosongkan agar tidak diubah; bila diisi berarti reset password. */
    public void update(int id, String username, String fullName, String role, String password)
            throws ValidationException {
        auth.requireAdmin();
        User u = dao.findById(id);
        if (u == null) throw new ValidationException("Akun tidak ditemukan.");
        boolean wasAdmin = u.isAdmin();
        fill(u, username, fullName, role, u);
        if (wasAdmin && !u.isAdmin() && countAdmins() <= 1) {
            throw new ValidationException("Harus ada minimal satu Admin. Peran tidak dapat diubah.");
        }
        if (password != null && !password.isEmpty()) {
            if (password.length() < 6) throw new ValidationException("Password minimal 6 karakter.");
            u.setPasswordHash(PasswordUtil.hash(password));
        }
        dao.update(u);
    }

    public void delete(int id) throws ValidationException {
        auth.requireAdmin();
        User u = dao.findById(id);
        if (u == null) return;
        if (auth.current() != null && auth.current().getId() == id) {
            throw new ValidationException("Akun yang sedang dipakai tidak dapat dihapus.");
        }
        if (u.isAdmin() && countAdmins() <= 1) throw new ValidationException("Admin terakhir tidak dapat dihapus.");
        dao.delete(id);
    }

    private int countAdmins() {
        int n = 0;
        for (User u : dao.findAll()) if (u.isAdmin()) n++;
        return n;
    }

    private void fill(User u, String username, String fullName, String role, User self) throws ValidationException {
        String un = Validator.required(username, "Username");
        if (!un.matches("[A-Za-z0-9_.]{3,30}")) {
            throw new ValidationException("Username 3-30 karakter: huruf, angka, titik, atau garis bawah.");
        }
        User other = dao.findByUsername(un);
        if (other != null && (self == null || other.getId() != self.getId())) {
            throw new ValidationException("Username \"" + un + "\" sudah dipakai.");
        }
        if (!User.ADMIN.equals(role) && !User.USER.equals(role)) throw new ValidationException("Peran tidak valid.");
        u.setUsername(un);
        u.setFullName(Validator.required(fullName, "Nama lengkap"));
        u.setRole(role);
    }
}
