package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import tourneyhub.model.Game;

public class GameDao extends BaseDao<Game> {
    @Override protected String table() { return "games"; }
    @Override protected String[] columns() { return new String[] { "name", "genre", "platform", "team_size" }; }

    @Override
    protected Game map(ResultSet rs) throws SQLException {
        return new Game(rs.getInt("id"), rs.getString("name"), rs.getString("genre"),
                rs.getString("platform"), rs.getInt("team_size"));
    }

    @Override
    protected Object[] values(Game g) {
        return new Object[] { g.getName(), g.getGenre(), g.getPlatform(), g.getTeamSize() };
    }

    @Override protected int getId(Game g) { return g.getId(); }
    @Override protected void setId(Game g, int id) { g.setId(id); }

    public boolean nameExists(String name, int excludeId) {
        return scalar("SELECT COUNT(*) FROM games WHERE LOWER(name) = LOWER(?) AND id <> ?", name, excludeId) > 0;
    }
}
