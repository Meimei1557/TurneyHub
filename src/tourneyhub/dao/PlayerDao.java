package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import tourneyhub.model.Player;

public class PlayerDao extends BaseDao<Player> {
    @Override protected String table() { return "players"; }

    @Override
    protected String[] columns() {
        return new String[] { "team_id", "name", "nickname", "player_role", "nim" };
    }


    @Override
    protected Player map(ResultSet rs) throws SQLException {
        return new Player(rs.getInt("id"), rs.getInt("team_id"), rs.getString("name"),
                rs.getString("nickname"), rs.getString("player_role"), rs.getString("nim"));
    }

    @Override
    protected Object[] values(Player p) {
        return new Object[] { p.getTeamId(), p.getName(), p.getNickname(), p.getRole(), p.getNim() };
    }

    @Override protected int getId(Player p) { return p.getId(); }
    @Override protected void setId(Player p, int id) { p.setId(id); }

    public long countByTeam(int teamId) {
        return scalar("SELECT COUNT(*) FROM players WHERE team_id = ?", teamId);
    }

    /** id tim -> jumlah pemain. */
    public Map<Integer, Integer> countPerTeam() {
        return intMap("SELECT team_id, COUNT(*) FROM players GROUP BY team_id");
    }
}
