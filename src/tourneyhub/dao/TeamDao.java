package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import tourneyhub.model.Team;

public class TeamDao extends JdbcDao<Team> {

    public TeamDao() { super("teams"); }

    @Override
    protected Team map(ResultSet rs) throws SQLException {
        return new Team(rs.getInt("id"), rs.getString("name"), rs.getString("captain"),
                rs.getString("contact"), rs.getString("campus"), rs.getInt("members"));
    }

    @Override protected String insertSql() {
        return "INSERT INTO teams (name, captain, contact, campus, members) VALUES (?,?,?,?,?)";
    }
    @Override protected Object[] insertParams(Team t) {
        return new Object[] { t.getName(), t.getCaptain(), t.getContact(), t.getCampus(), t.getMembers() };
    }
    @Override protected String updateSql() {
        return "UPDATE teams SET name=?, captain=?, contact=?, campus=?, members=? WHERE id=?";
    }
    @Override protected Object[] updateParams(Team t) { return insertParams(t); }
    @Override protected int getId(Team t) { return t.getId(); }
    @Override protected void setId(Team t, int id) { t.setId(id); }
}
