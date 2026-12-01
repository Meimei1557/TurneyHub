package tourneyhub.dao;

import tourneyhub.model.Team;

public class TeamDao extends CsvDao<Team> {

    public TeamDao() { super("teams.csv"); }

    @Override
    protected Team fromRow(String[] c) {
        return new Team(Integer.parseInt(c[0]), c[1], c[2], c[3], c[4], Integer.parseInt(c[5]));
    }

    @Override
    protected String[] toRow(Team t) {
        return new String[] { String.valueOf(t.getId()), t.getName(), t.getCaptain(),
            t.getContact(), t.getCampus(), String.valueOf(t.getMembers()) };
    }

    @Override protected int getId(Team t) { return t.getId(); }
    @Override protected void setId(Team t, int id) { t.setId(id); }
}
