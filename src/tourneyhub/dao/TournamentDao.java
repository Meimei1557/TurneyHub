package tourneyhub.dao;

import java.time.LocalDate;
import tourneyhub.model.Tournament;

public class TournamentDao extends CsvDao<Tournament> {

    public TournamentDao() { super("tournaments.csv"); }

    @Override
    protected Tournament fromRow(String[] c) {
        return new Tournament(Integer.parseInt(c[0]), c[1], c[2], LocalDate.parse(c[3]),
                c[4], Integer.parseInt(c[5]), Long.parseLong(c[6]));
    }

    @Override
    protected String[] toRow(Tournament t) {
        return new String[] { String.valueOf(t.getId()), t.getName(), t.getGame(),
            t.getDate().toString(), t.getLocation(), String.valueOf(t.getQuota()),
            String.valueOf(t.getFee()) };
    }

    @Override protected int getId(Tournament t) { return t.getId(); }
    @Override protected void setId(Tournament t, int id) { t.setId(id); }
}
