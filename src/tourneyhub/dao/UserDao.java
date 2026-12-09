package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import tourneyhub.model.User;

public class UserDao extends JdbcDao<User> {

    public UserDao() { super("users"); }

    @Override
    protected User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("password_hash"),
                rs.getString("full_name"), rs.getString("user_role"));
    }

    public User findByUsername(String username) {
        List<User> list = query("SELECT * FROM users WHERE LOWER(username) = LOWER(?)", username);
        return list.isEmpty() ? null : list.get(0);
    }

    @Override protected String insertSql() {
        return "INSERT INTO users (username, password_hash, full_name, user_role) VALUES (?,?,?,?)";
    }
    @Override protected Object[] insertParams(User u) {
        return new Object[] { u.getUsername(), u.getPasswordHash(), u.getFullName(), u.getRole() };
    }
    @Override protected String updateSql() {
        return "UPDATE users SET username=?, password_hash=?, full_name=?, user_role=? WHERE id=?";
    }
    @Override protected Object[] updateParams(User u) { return insertParams(u); }
    @Override protected int getId(User u) { return u.getId(); }
    @Override protected void setId(User u, int id) { u.setId(id); }
}
