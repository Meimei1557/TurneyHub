package tourneyhub.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import tourneyhub.dao.AnnouncementDao;
import tourneyhub.model.Announcement;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;

/** Controller Pengumuman: Admin mengelola, semua pengguna boleh membaca. */
public class AnnouncementController {
    private final AnnouncementDao dao;
    private final AuthController auth;

    public AnnouncementController(AnnouncementDao dao, AuthController auth) {
        this.dao = dao;
        this.auth = auth;
    }

    /** Terbaru di atas. */
    public List<Announcement> findAll() {
        List<Announcement> list = new ArrayList<Announcement>(dao.findAll());
        Collections.reverse(list);
        return list;
    }

    public Announcement find(int id) { return dao.findById(id); }

    public List<Announcement> search(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Announcement> out = new ArrayList<Announcement>();
        for (Announcement a : findAll()) {
            if (k.isEmpty() || a.getTitle().toLowerCase().contains(k) || a.getContent().toLowerCase().contains(k)) out.add(a);
        }
        return out;
    }

    public void create(String title, String content) throws ValidationException {
        auth.requireAdmin();
        Announcement a = build(new Announcement(), title, content);
        a.setCreatedAt(LocalDate.now());
        a.setAuthor(auth.current().getFullName());
        dao.insert(a);
    }

    public void update(int id, String title, String content) throws ValidationException {
        auth.requireAdmin();
        Announcement a = dao.findById(id);
        if (a == null) throw new ValidationException("Pengumuman tidak ditemukan.");
        build(a, title, content);
        dao.update(a);
    }

    public void delete(int id) throws ValidationException {
        auth.requireAdmin();
        dao.delete(id);
    }

    private static Announcement build(Announcement a, String title, String content) throws ValidationException {
        String t = Validator.required(title, "Judul");
        String c = Validator.required(content, "Isi pengumuman");
        if (t.length() > 120) throw new ValidationException("Judul maksimal 120 karakter.");
        if (c.length() > 1000) throw new ValidationException("Isi pengumuman maksimal 1000 karakter.");
        a.setTitle(t);
        a.setContent(c);
        return a;
    }
}
