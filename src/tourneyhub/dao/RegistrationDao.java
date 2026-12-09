package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import tourneyhub.model.Registration;

public class RegistrationDao extends JdbcDao<Registration> {

    public RegistrationDao() { super("registrations"); }

    @Override
    protected Registration map(ResultSet rs) throws SQLException {
        Registration r = new Registration(rs.getInt("id"), rs.getInt("tournament_id"), rs.getInt("team_id"),
                rs.getDate("registered_at").toLocalDate(), rs.getString("payment_status"), rs.getString("notes"));
        r.setTeamName(rs.getString("team_name"));
        r.setOwnerId(rs.getInt("owner_id"));
        return r;
    }

    @Override protected String insertSql() {
        return "INSERT INTO registrations (tournament_id, team_id, team_name, registered_at, payment_status, notes, owner_id)"
                + " VALUES (?,?,?,?,?,?,?)";
    }
    @Override protected Object[] insertParams(Registration r) {
        return new Object[] { r.getTournamentId(), r.getTeamId(), r.getTeamName(),
            java.sql.Date.valueOf(r.getRegisteredAt()), r.getPaymentStatus(), r.getNotes(), r.getOwnerId() };
    }
    @Override protected String updateSql() {
        return "UPDATE registrations SET tournament_id=?, team_id=?, team_name=?, registered_at=?, payment_status=?,"
                + " notes=?, owner_id=? WHERE id=?";
    }
    @Override protected Object[] updateParams(Registration r) { return insertParams(r); }
    @Override protected int getId(Registration r) { return r.getId(); }
    @Override protected void setId(Registration r, int id) { r.setId(id); }
}
