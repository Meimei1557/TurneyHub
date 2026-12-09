package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import tourneyhub.model.BracketMatch;

public class BracketDao extends JdbcDao<BracketMatch> {

    public BracketDao() { super("brackets"); }

    @Override
    protected BracketMatch map(ResultSet rs) throws SQLException {
        BracketMatch m = new BracketMatch(rs.getInt("id"), rs.getInt("tournament_id"), rs.getString("round_name"),
                rs.getString("team_a_name"), rs.getString("team_b_name"),
                rs.getInt("score_a"), rs.getInt("score_b"), rs.getBoolean("played"));
        m.setStatus(rs.getString("match_status"));
        m.setKickoff(rs.getString("kickoff"));
        return m;
    }

    @Override protected String insertSql() {
        return "INSERT INTO brackets (tournament_id, round_name, team_a_name, team_b_name, score_a, score_b, played, match_status, kickoff)"
                + " VALUES (?,?,?,?,?,?,?,?,?)";
    }
    @Override protected Object[] insertParams(BracketMatch m) {
        return new Object[] { m.getTournamentId(), m.getRound(), m.getTeamAName(), m.getTeamBName(),
            m.getScoreA(), m.getScoreB(), m.isPlayed(), m.getStatus(), m.getKickoff() };
    }
    @Override protected String updateSql() {
        return "UPDATE brackets SET tournament_id=?, round_name=?, team_a_name=?, team_b_name=?, score_a=?, score_b=?,"
                + " played=?, match_status=?, kickoff=? WHERE id=?";
    }
    @Override protected Object[] updateParams(BracketMatch m) { return insertParams(m); }
    @Override protected int getId(BracketMatch m) { return m.getId(); }
    @Override protected void setId(BracketMatch m, int id) { m.setId(id); }
}
