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

    /** Mengutamakan nama tim tersimpan; data lama tetap dibaca melalui teamId. */
    public String teamName(Registration registration) {
        if (registration == null) return "";
        String name = registration.getTeamName();
        return name == null || name.trim().isEmpty()
                ? teamName(registration.getTeamId()) : name;
    }

    public List<Registration> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Registration> out = new ArrayList<Registration>();
        for (Registration r : dao.findAll()) {
            if (k.isEmpty() || tournamentName(r.getTournamentId()).toLowerCase().contains(k)
                    || teamName(r).toLowerCase().contains(k)
                    || r.getPaymentStatus().toLowerCase().contains(k)
                    || r.getNotes().toLowerCase().contains(k)) {
                out.add(r);
            }
        }
        return out;
    }

    public void create(Tournament tournament, String teamName, String status, String notes)
            throws ValidationException {
        String name = tourneyhub.util.Validator.required(teamName, "Nama tim");
        check(null, tournament, name, status);
        Registration r = new Registration(0, tournament.getId(), name, LocalDate.now(),
                status, notes == null ? "" : notes.trim());
        dao.insert(r);
    }

    /** Kompatibilitas untuk pemanggil lama yang masih mengirim entitas Tim. */
    public void create(Tournament tournament, Team team, String status, String notes)
            throws ValidationException {
        create(tournament, team == null ? "" : team.getName(), status, notes);
    }

    public void update(int id, Tournament tournament, String teamName, String status, String notes)
            throws ValidationException {
        Registration r = dao.findById(id);
        if (r == null) throw new ValidationException("Data pendaftaran tidak ditemukan.");
        String name = tourneyhub.util.Validator.required(teamName, "Nama tim");
        check(r, tournament, name, status);
        r.setTournamentId(tournament.getId());
        r.setTeamId(0);
        r.setTeamName(name);
        r.setPaymentStatus(status);
        r.setNotes(notes == null ? "" : notes.trim());
        dao.update(r);
    }

    /** Kompatibilitas untuk pemanggil lama yang masih mengirim entitas Tim. */
    public void update(int id, Tournament tournament, Team team, String status, String notes)
            throws ValidationException {
        update(id, tournament, team == null ? "" : team.getName(), status, notes);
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

    private void check(Registration self, Tournament tournament, String teamName, String status)
            throws ValidationException {
        if (tournament == null) throw new ValidationException("Pilih turnamen terlebih dahulu.");
        if (teamName == null || teamName.trim().isEmpty())
            throw new ValidationException("Nama tim wajib diisi.");
        if (status == null) throw new ValidationException("Pilih status pembayaran.");
        String normalized = teamName.trim();
        boolean cancelled = Registration.DIBATALKAN.equals(status);
        int active = 0;
        for (Registration r : dao.findAll()) {
            if (self != null && r.getId() == self.getId()) continue;
            if (r.getTournamentId() == tournament.getId()) {
                if (teamName(r).equalsIgnoreCase(normalized)) {
                    throw new ValidationException("Tim \"" + normalized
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
