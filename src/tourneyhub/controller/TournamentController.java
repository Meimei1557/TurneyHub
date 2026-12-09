package tourneyhub.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import tourneyhub.dao.RegistrationDao;
import tourneyhub.dao.TournamentDao;
import tourneyhub.model.Registration;
import tourneyhub.model.Tournament;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;

/** Controller untuk entitas Turnamen: validasi input + aturan bisnis. */
public class TournamentController {
    private final TournamentDao dao;
    private final RegistrationDao regDao;
    private final AuthController auth;

    public TournamentController(TournamentDao dao, RegistrationDao regDao, AuthController auth) {
        this.auth = auth;
        this.dao = dao;
        this.regDao = regDao;
    }

    public List<Tournament> findAll() { return dao.findAll(); }

    public Tournament find(int id) { return dao.findById(id); }

    public List<Tournament> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Tournament> out = new ArrayList<Tournament>();
        for (Tournament t : dao.findAll()) {
            if (k.isEmpty() || t.getName().toLowerCase().contains(k)
                    || t.getGame().toLowerCase().contains(k)
                    || t.getLocation().toLowerCase().contains(k)) {
                out.add(t);
            }
        }
        return out;
    }

    public void create(String name, String game, String date, String location,
                       String quota, String fee) throws ValidationException {
        create(name, game, date, location, quota, fee, Tournament.PENDAFTARAN);
    }

    public void create(String name, String game, String date, String location,
                       String quota, String fee, String phase) throws ValidationException {
        auth.requireAdmin();
        Tournament t = build(new Tournament(), name, game, date, location, quota, fee);
        t.setPhase(checkPhase(phase));
        dao.insert(t);
    }

    public void update(int id, String name, String game, String date, String location,
                       String quota, String fee) throws ValidationException {
        Tournament t = dao.findById(id);
        update(id, name, game, date, location, quota, fee, t == null ? Tournament.PENDAFTARAN : t.getPhase());
    }

    private static String checkPhase(String phase) throws ValidationException {
        for (String p : Tournament.PHASES) if (p.equals(phase)) return p;
        throw new ValidationException("Tahap turnamen tidak dikenal.");
    }

    /** Mengubah tahap turnamen (dipakai tombol Mulai / Selesaikan Turnamen). */
    public void setPhase(int id, String phase) throws ValidationException {
        auth.requireAdmin();
        Tournament t = dao.findById(id);
        if (t == null) throw new ValidationException("Data turnamen tidak ditemukan.");
        t.setPhase(checkPhase(phase));
        dao.update(t);
    }

    public void update(int id, String name, String game, String date, String location,
                       String quota, String fee, String phase) throws ValidationException {
        auth.requireAdmin();
        Tournament t = dao.findById(id);
        if (t == null) throw new ValidationException("Data turnamen tidak ditemukan.");
        build(t, name, game, date, location, quota, fee);
        t.setPhase(checkPhase(phase));
        if (t.getQuota() < activeRegistrations(id)) {
            throw new ValidationException("Kuota tidak boleh lebih kecil dari jumlah pendaftar aktif ("
                    + activeRegistrations(id) + ").");
        }
        dao.update(t);
    }

    public void delete(int id) throws ValidationException {
        auth.requireAdmin();
        for (Registration r : regDao.findAll()) {
            if (r.getTournamentId() == id) {
                throw new ValidationException(
                        "Turnamen tidak bisa dihapus karena sudah memiliki pendaftaran.\n"
                        + "Hapus pendaftarannya terlebih dahulu.");
            }
        }
        dao.delete(id);
    }

    /** Jumlah pendaftar yang belum dibatalkan. */
    public int activeRegistrations(int tournamentId) {
        int n = 0;
        for (Registration r : regDao.findAll()) {
            if (r.getTournamentId() == tournamentId
                    && !Registration.DIBATALKAN.equals(r.getPaymentStatus())) n++;
        }
        return n;
    }

    /** Status tampilan: Selesai / Berlangsung / Ditutup / Penuh / Dibuka. */
    public String statusOf(Tournament t) {
        if (Tournament.SELESAI.equals(t.getPhase())) return "Selesai";
        if (Tournament.BERLANGSUNG.equals(t.getPhase())) return "Berlangsung";
        if (t.getDate().isBefore(LocalDate.now())) return "Ditutup";
        if (activeRegistrations(t.getId()) >= t.getQuota()) return "Penuh";
        return "Dibuka";
    }

    private Tournament build(Tournament t, String name, String game, String date,
                             String location, String quota, String fee) throws ValidationException {
        t.setName(Validator.limit(Validator.required(name, "Nama turnamen"), "Nama turnamen", 100));
        // Cabang dikunci ke futsal agar data turnamen tidak dapat berisi olahraga lain.
        t.setGame("Futsal");
        t.setDate(Validator.date(date, "Tanggal"));
        t.setLocation(Validator.limit(Validator.required(location, "Lokasi"), "Lokasi", 120));
        t.setQuota(Validator.positiveInt(quota, "Kuota tim"));
        t.setFee(Validator.nonNegativeLong(fee, "Biaya pendaftaran"));
        return t;
    }
}
