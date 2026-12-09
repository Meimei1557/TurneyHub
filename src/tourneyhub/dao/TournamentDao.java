package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import tourneyhub.model.Tournament;

public class TournamentDao extends JdbcDao<Tournament> {

    public TournamentDao() { super("tournaments"); }

    @Override
    protected Tournament map(ResultSet rs) throws SQLException {
        Tournament t = new Tournament(rs.getInt("id"), rs.getString("name"), rs.getString("game"),
                rs.getDate("event_date").toLocalDate(), rs.getString("location"),
                rs.getInt("quota"), rs.getLong("fee"));
        t.setPhase(rs.getString("phase"));
        return t;
    }

    @Override protected String insertSql() {
        return "INSERT INTO tournaments (name, game, event_date, location, quota, fee, phase) VALUES (?,?,?,?,?,?,?)";
    }
    @Override protected Object[] insertParams(Tournament t) {
        return new Object[] { t.getName(), t.getGame(), java.sql.Date.valueOf(t.getDate()),
            t.getLocation(), t.getQuota(), t.getFee(), t.getPhase() };
    }
    @Override protected String updateSql() {
        return "UPDATE tournaments SET name=?, game=?, event_date=?, location=?, quota=?, fee=?, phase=? WHERE id=?";
    }
    @Override protected Object[] updateParams(Tournament t) { return insertParams(t); }
    @Override protected int getId(Tournament t) { return t.getId(); }
    @Override protected void setId(Tournament t, int id) { t.setId(id); }
}
