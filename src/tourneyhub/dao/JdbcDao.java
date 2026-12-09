package tourneyhub.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import tourneyhub.db.DataAccessException;
import tourneyhub.db.Database;

/**
 * DAO generik berbasis JDBC (pengganti CsvDao): tiap kelas turunan hanya
 * menyebut nama tabel, cara membaca baris, dan SQL simpan/ubah.
 */
public abstract class JdbcDao<T> {
    private final String table;

    protected JdbcDao(String table) { this.table = table; }

    protected abstract T map(ResultSet rs) throws SQLException;
    /** SQL INSERT (tanpa id) dengan tanda tanya. */
    protected abstract String insertSql();
    protected abstract Object[] insertParams(T item);
    /** SQL UPDATE ... WHERE id = ? (id sebagai parameter terakhir). */
    protected abstract String updateSql();
    protected abstract Object[] updateParams(T item);
    protected abstract int getId(T item);
    protected abstract void setId(T item, int id);

    protected final List<T> query(String sql, Object... params) {
        List<T> out = new ArrayList<T>();
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs));
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Gagal membaca data: " + ex.getMessage(), ex);
        }
        return out;
    }

    protected static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) ps.setObject(i + 1, params[i]);
    }

    public final List<T> findAll() { return query("SELECT * FROM " + table + " ORDER BY id"); }

    public final T findById(int id) {
        List<T> list = query("SELECT * FROM " + table + " WHERE id = ?", id);
        return list.isEmpty() ? null : list.get(0);
    }

    public final T insert(T item) {
        Connection c = Database.get();
        try (PreparedStatement ps = c.prepareStatement(insertSql(), Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, insertParams(item));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) setId(item, keys.getInt(1));
            }
            return item;
        } catch (SQLException ex) {
            throw new DataAccessException("Gagal menyimpan data: " + ex.getMessage(), ex);
        }
    }

    public final boolean update(T item) {
        Object[] p = updateParams(item);
        Object[] all = new Object[p.length + 1];
        System.arraycopy(p, 0, all, 0, p.length);
        all[p.length] = getId(item);
        return execute(updateSql(), all) > 0;
    }

    public final boolean delete(int id) {
        return execute("DELETE FROM " + table + " WHERE id = ?", id) > 0;
    }

    protected final int execute(String sql, Object... params) {
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Gagal mengubah data: " + ex.getMessage(), ex);
        }
    }
}
