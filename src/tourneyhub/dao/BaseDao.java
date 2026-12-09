package tourneyhub.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tourneyhub.db.DataAccessException;
import tourneyhub.db.Database;

/**
 * DAO generik berbasis JDBC. Subclass cukup menyebutkan nama tabel, kolom,
 * cara membaca baris (map) dan nilai yang disimpan (values).
 */
public abstract class BaseDao<T> {
    private static final DateTimeFormatter SQL_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    protected abstract String table();
    protected abstract String[] columns();
    protected abstract T map(ResultSet rs) throws SQLException;
    protected abstract Object[] values(T item);
    protected abstract int getId(T item);
    protected abstract void setId(T item, int id);

    protected String orderBy() { return "id"; }

    // ------------------------------------------------------------ CRUD dasar
    /** READ: semua data. */
    public List<T> findAll() {
        return query("SELECT * FROM " + table() + " ORDER BY " + orderBy());
    }

    /** READ: satu data (null bila tidak ada). */
    public T findById(int id) {
        List<T> list = query("SELECT * FROM " + table() + " WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    /** CREATE. */
    public T insert(T item) {
        String[] cols = columns();
        StringBuilder names = new StringBuilder();
        StringBuilder marks = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) { names.append(", "); marks.append(", "); }
            names.append(cols[i]);
            marks.append("?");
        }
        String sql = "INSERT INTO " + table() + " (" + names + ") VALUES (" + marks + ")";
        try (PreparedStatement ps = Database.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, values(item));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) setId(item, keys.getInt(1));
            }
            return item;
        } catch (SQLException ex) {
            throw new DataAccessException(ex.getMessage(), ex);
        }
    }

    /** UPDATE. */
    public void update(T item) {
        String[] cols = columns();
        StringBuilder set = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) set.append(", ");
            set.append(cols[i]).append(" = ?");
        }
        Object[] vals = values(item);
        Object[] all = new Object[vals.length + 1];
        System.arraycopy(vals, 0, all, 0, vals.length);
        all[vals.length] = getId(item);
        execute("UPDATE " + table() + " SET " + set + " WHERE id = ?", all);
    }

    /** DELETE. */
    public void delete(int id) {
        execute("DELETE FROM " + table() + " WHERE id = ?", id);
    }

    /** Menghapus seluruh isi tabel lalu mengembalikan nomor ID ke 1. */
    public void deleteAll() {
        execute("DELETE FROM " + table());
        execute("ALTER TABLE " + table() + " AUTO_INCREMENT = 1");
    }

    public long count() {
        return scalar("SELECT COUNT(*) FROM " + table());
    }

    /** Peta id -> nama, untuk menampilkan nama relasi di tabel. */
    public Map<Integer, String> names() {
        Map<Integer, String> out = new LinkedHashMap<Integer, String>();
        try (PreparedStatement ps = Database.get().prepareStatement("SELECT id, name FROM " + table() + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.put(rs.getInt(1), rs.getString(2));
            return out;
        } catch (SQLException ex) {
            throw new DataAccessException(ex.getMessage(), ex);
        }
    }

    // ------------------------------------------------------------ helper untuk subclass
    protected List<T> query(String sql, Object... params) {
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> out = new ArrayList<T>();
                while (rs.next()) out.add(map(rs));
                return out;
            }
        } catch (SQLException ex) {
            throw new DataAccessException(ex.getMessage(), ex);
        }
    }

    protected int execute(String sql, Object... params) {
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException(ex.getMessage(), ex);
        }
    }

    protected long scalar(String sql, Object... params) {
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException ex) {
            throw new DataAccessException(ex.getMessage(), ex);
        }
    }

    /** Query dua kolom angka (kunci, nilai) -> Map. */
    protected Map<Integer, Integer> intMap(String sql, Object... params) {
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                Map<Integer, Integer> out = new LinkedHashMap<Integer, Integer>();
                while (rs.next()) out.put(rs.getInt(1), rs.getInt(2));
                return out;
            }
        } catch (SQLException ex) {
            throw new DataAccessException(ex.getMessage(), ex);
        }
    }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p == null) {
                ps.setNull(i + 1, Types.VARCHAR);
            } else if (p instanceof LocalDate) {
                ps.setString(i + 1, p.toString());
            } else if (p instanceof LocalDateTime) {
                ps.setString(i + 1, SQL_DATETIME.format((LocalDateTime) p));
            } else {
                ps.setObject(i + 1, p);
            }
        }
    }

    protected static LocalDate readDate(ResultSet rs, String col) throws SQLException {
        String s = rs.getString(col);
        return s == null ? null : LocalDate.parse(s.substring(0, 10));
    }

    protected static LocalDateTime readDateTime(ResultSet rs, String col) throws SQLException {
        String s = rs.getString(col);
        return s == null ? null : LocalDateTime.parse(s.substring(0, 19).replace(' ', 'T'));
    }
}
