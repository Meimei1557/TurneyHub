package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import tourneyhub.model.Match;

public class MatchDao extends BaseDao<Match> {
    @Override protected String table() { return "matches"; }

    @Override
    protected String[] columns() {
        return new String[] { "tournament_id", "round_name", "team_a_id", "team_b_id", "match_time",
            "score_a", "score_b", "match_status" };
    }


    @Override
    protected Match map(ResultSet rs) throws SQLException {
        return new Match(rs.getInt("id"), rs.getInt("tournament_id"), rs.getString("round_name"),
                rs.getInt("team_a_id"), rs.getInt("team_b_id"), readDateTime(rs, "match_time"),
                rs.getInt("score_a"), rs.getInt("score_b"), rs.getString("match_status"));
    }

    @Override
    protected Object[] values(Match m) {
        return new Object[] { m.getTournamentId(), m.getRoundName(), m.getTeamAId(), m.getTeamBId(),
            m.getTime(), m.getScoreA(), m.getScoreB(), m.getStatus() };
    }

    @Override protected int getId(Match m) { return m.getId(); }
    @Override protected void setId(Match m, int id) { m.setId(id); }

    @Override
    public Map<Integer, String> names() {
        throw new UnsupportedOperationException("Tabel matches tidak punya kolom name");
    }

    public long countFinished() {
        return scalar("SELECT COUNT(*) FROM matches WHERE match_status = 'Selesai'");
    }

    public long countByTournament(int tournamentId) {
        return scalar("SELECT COUNT(*) FROM matches WHERE tournament_id = ?", tournamentId);
    }

    public long countByTeam(int teamId) {
        return scalar("SELECT COUNT(*) FROM matches WHERE team_a_id = ? OR team_b_id = ?", teamId, teamId);
    }

    /** Pertandingan yang belum selesai, terdekat lebih dulu. */
    public List<Match> upcoming(int limit) {
        return query("SELECT * FROM matches WHERE match_status <> 'Selesai' ORDER BY match_time, id LIMIT " + limit);
    }

    public List<Match> finishedByTournament(int tournamentId) {
        return query("SELECT * FROM matches WHERE tournament_id = ? AND match_status = 'Selesai' ORDER BY match_time, id",
                tournamentId);
    }
}
