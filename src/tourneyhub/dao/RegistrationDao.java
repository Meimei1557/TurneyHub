package tourneyhub.dao;

import java.time.LocalDate;
import tourneyhub.model.Registration;

public class RegistrationDao extends CsvDao<Registration> {

    public RegistrationDao() { super("registrations.csv"); }

    @Override
    protected Registration fromRow(String[] c) {
        Registration registration = new Registration(Integer.parseInt(c[0]), Integer.parseInt(c[1]),
                Integer.parseInt(c[2]), LocalDate.parse(c[3]), c[4], c.length > 5 ? c[5] : "");
        if (c.length > 6) registration.setTeamName(c[6]);
        return registration;
    }

    @Override
    protected String[] toRow(Registration r) {
        return new String[] { String.valueOf(r.getId()), String.valueOf(r.getTournamentId()),
            String.valueOf(r.getTeamId()), r.getRegisteredAt().toString(),
            r.getPaymentStatus(), r.getNotes(), r.getTeamName() };
    }

    @Override protected int getId(Registration r) { return r.getId(); }
    @Override protected void setId(Registration r, int id) { r.setId(id); }
}
