package tourneyhub.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import tourneyhub.model.Sponsor;

public class SponsorDao extends BaseDao<Sponsor> {
    @Override protected String table() { return "sponsors"; }

    @Override
    protected String[] columns() {
        return new String[] { "tournament_id", "name", "tier", "contact", "amount" };
    }

    @Override
    protected Sponsor map(ResultSet rs) throws SQLException {
        return new Sponsor(rs.getInt("id"), rs.getInt("tournament_id"), rs.getString("name"),
                rs.getString("tier"), rs.getString("contact"), rs.getLong("amount"));
    }

    @Override
    protected Object[] values(Sponsor s) {
        return new Object[] { s.getTournamentId(), s.getName(), s.getTier(), s.getContact(), s.getAmount() };
    }

    @Override protected int getId(Sponsor s) { return s.getId(); }
    @Override protected void setId(Sponsor s, int id) { s.setId(id); }

    public long totalAmount() {
        return scalar("SELECT COALESCE(SUM(amount), 0) FROM sponsors");
    }
}
