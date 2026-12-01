package tourneyhub.controller;

import java.util.ArrayList;
import java.util.List;
import tourneyhub.dao.RegistrationDao;
import tourneyhub.dao.TeamDao;
import tourneyhub.model.Registration;
import tourneyhub.model.Team;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;

/** Controller untuk entitas Tim. */
public class TeamController {
    private final TeamDao dao;
    private final RegistrationDao regDao;

    public TeamController(TeamDao dao, RegistrationDao regDao) {
        this.dao = dao;
        this.regDao = regDao;
    }

    public List<Team> findAll() { return dao.findAll(); }

    public Team find(int id) { return dao.findById(id); }

    public List<Team> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Team> out = new ArrayList<Team>();
        for (Team t : dao.findAll()) {
            if (k.isEmpty() || t.getName().toLowerCase().contains(k)
                    || t.getCaptain().toLowerCase().contains(k)
                    || t.getCampus().toLowerCase().contains(k)) {
                out.add(t);
            }
        }
        return out;
    }

    public void create(String name, String captain, String contact, String campus,
                       String members) throws ValidationException {
        Team t = build(new Team(), name, captain, contact, campus, members, -1);
        dao.insert(t);
    }

    public void update(int id, String name, String captain, String contact, String campus,
                       String members) throws ValidationException {
        Team t = dao.findById(id);
        if (t == null) throw new ValidationException("Data tim tidak ditemukan.");
        build(t, name, captain, contact, campus, members, id);
        dao.update(t);
    }

    public void delete(int id) throws ValidationException {
        for (Registration r : regDao.findAll()) {
            if (r.getTeamId() == id) {
                throw new ValidationException(
                        "Tim tidak bisa dihapus karena masih terdaftar di turnamen.\n"
                        + "Hapus pendaftarannya terlebih dahulu.");
            }
        }
        dao.delete(id);
    }

    private Team build(Team t, String name, String captain, String contact, String campus,
                       String members, int selfId) throws ValidationException {
        String n = Validator.required(name, "Nama tim");
        for (Team other : dao.findAll()) {
            if (other.getId() != selfId && other.getName().equalsIgnoreCase(n)) {
                throw new ValidationException("Nama tim \"" + n + "\" sudah dipakai.");
            }
        }
        t.setName(n);
        t.setCaptain(Validator.required(captain, "Nama kapten"));
        t.setContact(Validator.phone(contact, "Kontak"));
        t.setCampus(Validator.required(campus, "Asal kampus / instansi"));
        int m = Validator.positiveInt(members, "Jumlah anggota");
        if (m > 10) throw new ValidationException("Jumlah anggota maksimal 10 orang.");
        t.setMembers(m);
        return t;
    }
}
