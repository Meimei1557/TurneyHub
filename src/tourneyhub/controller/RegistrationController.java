package tourneyhub.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tourneyhub.dao.RegistrationDao;
import tourneyhub.dao.TeamDao;
import tourneyhub.dao.TournamentDao;
import tourneyhub.model.Registration;
import tourneyhub.model.Team;
import tourneyhub.model.Tournament;
import tourneyhub.util.ValidationException;

/** Controller untuk Pendaftaran: menghubungkan Tim dengan Turnamen. */
public class RegistrationController {
    private final RegistrationDao dao;
    private final TournamentDao tournamentDao;
    private final TeamDao teamDao;

    public RegistrationController(RegistrationDao dao, TournamentDao tournamentDao, TeamDao teamDao) {
        this.dao = dao;
        this.tournamentDao = tournamentDao;
        this.teamDao = teamDao;
    }

    public List<Registration> findAll() { return dao.findAll(); }

    public Registration find(int id) { return dao.findById(id); }

    public String tournamentName(int id) {
        Tournament t = tournamentDao.findById(id);
        return t == null ? "(dihapus)" : t.getName();
    }

    public String teamName(int id) {
        Team t = teamDao.findById(id);
        return t == null ? "(dihapus)" : t.getName();
    }

    public List<Registration> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Registration> out = new ArrayList<Registration>();
        for (Registration r : dao.findAll()) {
            if (k.isEmpty() || tournamentName(r.getTournamentId()).toLowerCase().contains(k)
                    || teamName(r.getTeamId()).toLowerCase().contains(k)
                    || r.getPaymentStatus().toLowerCase().contains(k)) {
                out.add(r);
            }
        }
        return out;
    }

    public void create(Tournament tournament, Team team, String status, String notes)
            throws ValidationException {
        check(null, tournament, team, status);
        Registration r = new Registration(0, tournament.getId(), team.getId(), LocalDate.now(),
                status, notes == null ? "" : notes.trim());
        dao.insert(r);
    }

    public void update(int id, Tournament tournament, Team team, String status, String notes)
            throws ValidationException {
        Registration r = dao.findById(id);
        if (r == null) throw new ValidationException("Data pendaftaran tidak ditemukan.");
        check(r, tournament, team, status);
        r.setTournamentId(tournament.getId());
        r.setTeamId(team.getId());
        r.setPaymentStatus(status);
        r.setNotes(notes == null ? "" : notes.trim());
        dao.update(r);
    }

    public void delete(int id) { dao.delete(id); }

    /** Total pemasukan dari pendaftaran berstatus Lunas. */
    public long totalRevenue() {
        long sum = 0;
        for (Registration r : dao.findAll()) {
            if (Registration.LUNAS.equals(r.getPaymentStatus())) {
                Tournament t = tournamentDao.findById(r.getTournamentId());
                if (t != null) sum += t.getFee();
            }
        }
        return sum;
    }

    private void check(Registration self, Tournament tournament, Team team, String status)
            throws ValidationException {
        if (tournament == null) throw new ValidationException("Pilih turnamen terlebih dahulu.");
        if (team == null) throw new ValidationException("Pilih tim terlebih dahulu.");
        if (status == null) throw new ValidationException("Pilih status pembayaran.");
        boolean cancelled = Registration.DIBATALKAN.equals(status);
        int active = 0;
        for (Registration r : dao.findAll()) {
            if (self != null && r.getId() == self.getId()) continue;
            if (r.getTournamentId() == tournament.getId()) {
                if (r.getTeamId() == team.getId()) {
                    throw new ValidationException("Tim \"" + team.getName()
                            + "\" sudah terdaftar di turnamen ini.");
                }
                if (!Registration.DIBATALKAN.equals(r.getPaymentStatus())) active++;
            }
        }
        if (!cancelled && active >= tournament.getQuota()) {
            throw new ValidationException("Kuota turnamen \"" + tournament.getName() + "\" sudah penuh ("
                    + tournament.getQuota() + " tim).");
        }
    }
}
