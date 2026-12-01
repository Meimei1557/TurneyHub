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

    public TournamentController(TournamentDao dao, RegistrationDao regDao) {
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
        Tournament t = build(new Tournament(), name, game, date, location, quota, fee);
        dao.insert(t);
    }

    public void update(int id, String name, String game, String date, String location,
                       String quota, String fee) throws ValidationException {
        Tournament t = dao.findById(id);
        if (t == null) throw new ValidationException("Data turnamen tidak ditemukan.");
        build(t, name, game, date, location, quota, fee);
        if (t.getQuota() < activeRegistrations(id)) {
            throw new ValidationException("Kuota tidak boleh lebih kecil dari jumlah pendaftar aktif ("
                    + activeRegistrations(id) + ").");
        }
        dao.update(t);
    }

    public void delete(int id) throws ValidationException {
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

    /** Status turunan: Selesai / Penuh / Dibuka. */
    public String statusOf(Tournament t) {
        if (t.getDate().isBefore(LocalDate.now())) return "Selesai";
        if (activeRegistrations(t.getId()) >= t.getQuota()) return "Penuh";
        return "Dibuka";
    }

    private Tournament build(Tournament t, String name, String game, String date,
                             String location, String quota, String fee) throws ValidationException {
        t.setName(Validator.required(name, "Nama turnamen"));
        // Cabang dikunci ke futsal agar data turnamen tidak dapat berisi olahraga lain.
        t.setGame("Futsal");
        t.setDate(Validator.date(date, "Tanggal"));
        t.setLocation(Validator.required(location, "Lokasi"));
        t.setQuota(Validator.positiveInt(quota, "Kuota tim"));
        t.setFee(Validator.nonNegativeLong(fee, "Biaya pendaftaran"));
        return t;
    }
}
