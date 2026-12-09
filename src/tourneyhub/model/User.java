package tourneyhub.model;

/** Akun pengguna aplikasi. Ada dua peran: Admin dan User. */
public class User {
    public static final String ADMIN = "Admin";
    public static final String USER = "User";

    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String role;

    public User() { }

    public User(int id, String username, String passwordHash, String fullName, String role) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public boolean isAdmin() { return ADMIN.equals(role); }
}
