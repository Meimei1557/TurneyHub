package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import tourneyhub.model.Announcement;

/** Akses tabel announcements. */
public class AnnouncementDao extends JdbcDao<Announcement> {

    public AnnouncementDao() { super("announcements"); }

    @Override
    protected Announcement map(ResultSet rs) throws SQLException {
        return new Announcement(rs.getInt("id"), rs.getString("title"), rs.getString("content"),
                rs.getDate("created_at").toLocalDate(), rs.getString("author"));
    }

    @Override protected String insertSql() {
        return "INSERT INTO announcements (title, content, created_at, author) VALUES (?,?,?,?)";
    }
    @Override protected Object[] insertParams(Announcement a) {
        return new Object[] { a.getTitle(), a.getContent(), java.sql.Date.valueOf(a.getCreatedAt()), a.getAuthor() };
    }
    @Override protected String updateSql() {
        return "UPDATE announcements SET title=?, content=?, created_at=?, author=? WHERE id=?";
    }
    @Override protected Object[] updateParams(Announcement a) { return insertParams(a); }
    @Override protected int getId(Announcement a) { return a.getId(); }
    @Override protected void setId(Announcement a, int id) { a.setId(id); }
}
