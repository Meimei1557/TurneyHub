package tourneyhub.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tourneyhub.model.BracketMatch;

/**
 * Penghitungan skor: klasemen per turnamen dari pertandingan yang sudah dimainkan.
 * Menang = 3 poin, seri = 1 poin, kalah = 0. Urutan: poin, selisih gol, gol masuk, nama.
 */
public class StandingController {
    public static final int POINT_WIN = 3;
    public static final int POINT_DRAW = 1;

    public static class Row {
        public String team;
        public int played, won, drawn, lost, goalsFor, goalsAgainst, points;
        public int diff() { return goalsFor - goalsAgainst; }
    }

    private final BracketController brackets;

    public StandingController(BracketController brackets) { this.brackets = brackets; }

    public List<Row> table(int tournamentId) {
        Map<String, Row> rows = new LinkedHashMap<String, Row>();
        for (BracketMatch m : brackets.forTournament(tournamentId)) {
            String a = m.getTeamAName();
            String b = m.getTeamBName();
            if (a.isEmpty() || b.isEmpty()) continue;
            Row ra = rowOf(rows, a);
            Row rb = rowOf(rows, b);
            if (!m.isPlayed()) continue;
            ra.played++;
            rb.played++;
            ra.goalsFor += m.getScoreA();
            ra.goalsAgainst += m.getScoreB();
            rb.goalsFor += m.getScoreB();
            rb.goalsAgainst += m.getScoreA();
            if (m.getScoreA() > m.getScoreB()) {
                ra.won++;
                rb.lost++;
                ra.points += POINT_WIN;
            } else if (m.getScoreA() < m.getScoreB()) {
                rb.won++;
                ra.lost++;
                rb.points += POINT_WIN;
            } else {
                ra.drawn++;
                rb.drawn++;
                ra.points += POINT_DRAW;
                rb.points += POINT_DRAW;
            }
        }
        List<Row> list = new ArrayList<Row>(rows.values());
        Collections.sort(list, new Comparator<Row>() {
            @Override public int compare(Row x, Row y) {
                if (x.points != y.points) return y.points - x.points;
                if (x.diff() != y.diff()) return y.diff() - x.diff();
                if (x.goalsFor != y.goalsFor) return y.goalsFor - x.goalsFor;
                return x.team.compareToIgnoreCase(y.team);
            }
        });
        return list;
    }

    private static Row rowOf(Map<String, Row> rows, String team) {
        String key = team.toLowerCase();
        Row r = rows.get(key);
        if (r == null) {
            r = new Row();
            r.team = team;
            rows.put(key, r);
        }
        return r;
    }
}
