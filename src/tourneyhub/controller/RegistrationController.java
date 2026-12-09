package tourneyhub.controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;
import tourneyhub.dao.ProofDao;
import tourneyhub.dao.RegistrationDao;
import tourneyhub.dao.TeamDao;
import tourneyhub.dao.TournamentDao;
import tourneyhub.model.PaymentProof;
import tourneyhub.model.Registration;
import tourneyhub.model.Team;
import tourneyhub.model.Tournament;
import tourneyhub.model.User;
import tourneyhub.util.ValidationException;

/** Controller untuk Pendaftaran: menghubungkan Tim dengan Turnamen. */
public class RegistrationController {
    private final RegistrationDao dao;
    private final TournamentDao tournamentDao;
    private final TeamDao teamDao;
    private final ProofDao proofDao;
    private final AuthController auth;

    /** Ukuran maksimal file bukti pembayaran. */
    public static final long MAX_PROOF_BYTES = 25L * 1024 * 1024;
    /** Info rekening yang tampil di formulir User (ubah sesuai rekening panitia). */
    public static final String PAYMENT_INFO = "Transfer ke BCA 123 456 7890 a.n. TourneyHub";

    public RegistrationController(RegistrationDao dao, TournamentDao tournamentDao, TeamDao teamDao,
                                  ProofDao proofDao, AuthController auth) {
        this.proofDao = proofDao;
        this.auth = auth;
        this.dao = dao;
        this.tournamentDao = tournamentDao;
        this.teamDao = teamDao;
    }

    /** Admin melihat semua pendaftaran; User melihat pendaftaran miliknya sendiri. */
    public List<Registration> findAll() {
        User me = auth.current();
        if (me == null || me.isAdmin()) return dao.findAll();
        List<Registration> out = new ArrayList<Registration>();
        for (Registration r : dao.findAll()) if (r.getOwnerId() == me.getId()) out.add(r);
        return out;
    }

    /** Untuk perubahan data: User hanya mendapat pendaftarannya sendiri. */
    public Registration find(int id) {
        Registration r = dao.findById(id);
        if (r == null) return null;
        User me = auth.current();
        return me == null || me.isAdmin() || r.getOwnerId() == me.getId() ? r : null;
    }

    /** Untuk melihat bukti pembayaran: pemilik pendaftaran atau Admin. */
    /** Data tim pada pendaftaran (null bila tim belum tertaut). */
    public Team teamOf(Registration r) {
        return r.getTeamId() > 0 ? teamDao.findById(r.getTeamId()) : null;
    }

    public Registration findAny(int id) {
        return find(id);
    }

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
        for (Registration r : findAll()) {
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
        auth.requireAdmin();
        String name = tourneyhub.util.Validator.required(teamName, "Nama tim");
        check(null, tournament, name, status);
        Registration r = new Registration(0, tournament.getId(), name, LocalDate.now(),
                status, notes == null ? "" : notes.trim());
        r.setTeamId(teamIdFor(name));
        dao.insert(r);
    }

    /** Kompatibilitas untuk pemanggil lama yang masih mengirim entitas Tim. */
    public void create(Tournament tournament, Team team, String status, String notes)
            throws ValidationException {
        create(tournament, team == null ? "" : team.getName(), status, notes);
    }

    public void update(int id, Tournament tournament, String teamName, String status, String notes)
            throws ValidationException {
        auth.requireAdmin();
        Registration r = dao.findById(id);
        if (r == null) throw new ValidationException("Data pendaftaran tidak ditemukan.");
        String name = tourneyhub.util.Validator.required(teamName, "Nama tim");
        check(r, tournament, name, status);
        r.setTournamentId(tournament.getId());
        r.setTeamId(teamIdFor(name));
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

    public void delete(int id) throws ValidationException {
        auth.requireAdmin();
        dao.delete(id);
    }

    // ------------------------------------------------------------ khusus User
    /** User mendaftarkan timnya sendiri ke turnamen, boleh langsung melampirkan foto bukti bayar. */
    public void createByUser(Tournament tournament, String teamName, String contact, String members,
                             String notes, File proof) throws ValidationException {
        User me = auth.current();
        createByUser(tournament, teamName, me == null ? "" : me.getFullName(), contact, "-", members, notes, proof);
    }

    public void createByUser(Tournament tournament, String teamName, String captain, String contact,
                             String origin, String members, String notes, File proof)
            throws ValidationException {
        User me = auth.current();
        if (me == null || me.isAdmin()) throw new ValidationException("Fitur ini untuk akun User.");
        if (tournament == null) throw new ValidationException("Pilih turnamen terlebih dahulu.");
        if (!Tournament.PENDAFTARAN.equals(tournament.getPhase())) {
            throw new ValidationException("Pendaftaran ditutup: turnamen ini sudah " + tournament.getPhase().toLowerCase() + ".");
        }
        if (tournament.getDate().isBefore(LocalDate.now())) {
            throw new ValidationException("Turnamen ini sudah lewat, pendaftaran ditutup.");
        }
        tourneyhub.util.Validator.limit(notes, "Catatan", 255);
        tourneyhub.util.Validator.limit(teamName, "Nama tim", 80);
        tourneyhub.util.Validator.limit(captain, "Nama kapten", 80);
        tourneyhub.util.Validator.limit(origin, "Asal tim / instansi", 100);
        String cap = tourneyhub.util.Validator.required(captain, "Nama kapten");
        String org = tourneyhub.util.Validator.required(origin, "Asal tim / instansi");
        String name = tourneyhub.util.Validator.required(teamName, "Nama tim");
        String phone = tourneyhub.util.Validator.phone(contact, "Kontak (WhatsApp)");
        int count = tourneyhub.util.Validator.positiveInt(members, "Jumlah pemain");
        if (count > 10) throw new ValidationException("Jumlah pemain maksimal 10 orang.");
        check(null, tournament, name, Registration.BELUM_BAYAR);
        byte[] data = null;
        String mime = null;
        if (proof != null) {
            data = readProof(proof);
            mime = detectMime(data);
        }
        Team team = ownTeam(name, me);
        if (team == null) {
            team = teamDao.insert(new Team(0, name, cap, phone, org, count));
        }
        Registration r = new Registration(0, tournament.getId(), name, LocalDate.now(),
                data == null ? Registration.BELUM_BAYAR : Registration.MENUNGGU, notes == null ? "" : notes.trim());
        r.setTeamId(team.getId());
        r.setOwnerId(me.getId());
        dao.insert(r);
        if (data != null) proofDao.save(r.getId(), shortName(proof), mime, data, me.getFullName());
    }

    /** ID tim pada daftar Tim Peserta bila namanya sama, atau 0 bila belum ada. */
    private int teamIdFor(String name) {
        for (Team t : teamDao.findAll()) if (t.getName().equalsIgnoreCase(name)) return t.getId();
        return 0;
    }

    /** Tim bernama sama yang boleh dipakai ulang: belum dipakai akun lain. Null bila belum ada. */
    private Team ownTeam(String name, User me) throws ValidationException {
        for (Team t : teamDao.findAll()) {
            if (!t.getName().equalsIgnoreCase(name)) continue;
            for (Registration x : dao.findAll()) {
                if (x.getTeamId() == t.getId() && x.getOwnerId() != me.getId()) {
                    throw new ValidationException("Nama tim \"" + name + "\" sudah dipakai peserta lain. Gunakan nama berbeda.");
                }
            }
            return t;
        }
        return null;
    }

    /** User membatalkan pendaftarannya sendiri (yang belum Lunas). */
    public void cancel(int id) throws ValidationException {
        Registration r = find(id);
        if (r == null) throw new ValidationException("Pendaftaran tidak ditemukan.");
        if (auth.isAdmin()) throw new ValidationException("Admin memakai tombol Hapus.");
        if (Registration.LUNAS.equals(r.getPaymentStatus())) {
            throw new ValidationException("Pendaftaran yang sudah Lunas tidak dapat dibatalkan. Hubungi Admin.");
        }
        r.setPaymentStatus(Registration.DIBATALKAN);
        dao.update(r);
    }

    /** Mengunggah (atau mengganti) foto bukti. Pemilik atau Admin; status User menjadi Menunggu Verifikasi. */
    public void uploadProof(int id, File file) throws ValidationException {
        Registration r = find(id);
        if (r == null) throw new ValidationException("Pendaftaran tidak ditemukan.");
        if (Registration.LUNAS.equals(r.getPaymentStatus()) && !auth.isAdmin()) {
            throw new ValidationException("Pendaftaran sudah Lunas, bukti tidak perlu diunggah lagi.");
        }
        if (Registration.DIBATALKAN.equals(r.getPaymentStatus())) {
            throw new ValidationException("Pendaftaran ini sudah dibatalkan.");
        }
        byte[] data = readProof(file);
        String mime = detectMime(data);
        proofDao.save(id, shortName(file), mime, data, auth.current().getFullName());
        if (Registration.BELUM_BAYAR.equals(r.getPaymentStatus())) {
            r.setPaymentStatus(Registration.MENUNGGU);
            dao.update(r);
        }
    }

    public PaymentProof proof(int id) throws ValidationException {
        Registration r = findAny(id);
        if (r == null) throw new ValidationException("Pendaftaran tidak ditemukan.");
        PaymentProof p = proofDao.find(id);
        if (p == null) throw new ValidationException("Pendaftaran ini belum memiliki bukti pembayaran.");
        return p;
    }

    public Set<Integer> idsWithProof() { return proofDao.idsWithProof(); }

    private static String shortName(File f) {
        String n = f.getName();
        return n.length() > 150 ? n.substring(n.length() - 150) : n;
    }

    /** Batas aman yang pasti muat di max_allowed_packet bawaan XAMPP (1 MB). */
    private static final int SAFE_BYTES = 800 * 1024;

    private static byte[] readProof(File file) throws ValidationException {
        if (file == null || !file.isFile()) throw new ValidationException("Pilih file bukti pembayaran terlebih dahulu.");
        if (file.length() > 25L * 1024 * 1024) {
            throw new ValidationException("Ukuran file terlalu besar (maksimal 25 MB).");
        }
        try {
            byte[] data = Files.readAllBytes(file.toPath());
            String mime = detectMime(data);
            if (mime == null) throw new ValidationException("Format file harus JPG, PNG, atau PDF.");
            if (data.length <= SAFE_BYTES) return data;
            if ("application/pdf".equals(mime)) {
                throw new ValidationException("File PDF maksimal 800 KB. Kecilkan PDF-nya atau kirim sebagai foto (JPG/PNG).");
            }
            return shrinkImage(data);
        } catch (IOException ex) {
            throw new ValidationException("File tidak bisa dibaca: " + ex.getMessage());
        }
    }

    /** Foto besar otomatis dikecilkan (maks. 1600 px, JPEG) agar muat di database. */
    private static byte[] shrinkImage(byte[] data) throws ValidationException, IOException {
        java.awt.image.BufferedImage src = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(data));
        if (src == null) throw new ValidationException("Gambar tidak bisa dibaca. Coba foto lain.");
        double scale = Math.min(1.0, 1600.0 / Math.max(src.getWidth(), src.getHeight()));
        for (int attempt = 0; attempt < 8; attempt++) {
            int w = Math.max(1, (int) (src.getWidth() * scale)), h = Math.max(1, (int) (src.getHeight() * scale));
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = img.createGraphics();
            g.setColor(java.awt.Color.WHITE);
            g.fillRect(0, 0, w, h);
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, w, h, null);
            g.dispose();
            float quality = 0.8f;
            while (quality >= 0.4f) {
                java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
                javax.imageio.ImageWriter writer = javax.imageio.ImageIO.getImageWritersByFormatName("jpeg").next();
                javax.imageio.ImageWriteParam param = writer.getDefaultWriteParam();
                param.setCompressionMode(javax.imageio.ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
                try (javax.imageio.stream.ImageOutputStream ios = javax.imageio.ImageIO.createImageOutputStream(out)) {
                    writer.setOutput(ios);
                    writer.write(null, new javax.imageio.IIOImage(img, null, null), param);
                } finally {
                    writer.dispose();
                }
                if (out.size() <= SAFE_BYTES) return out.toByteArray();
                quality -= 0.15f;
            }
            scale *= 0.75;
        }
        throw new ValidationException("Gambar terlalu besar dan tidak bisa dikecilkan. Pakai foto lain.");
    }

    /** Jenis file dikenali dari isi file (bukan dari ekstensi). */
    static String detectMime(byte[] d) {
        if (d.length > 3 && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF) return "image/jpeg";
        if (d.length > 8 && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G') return "image/png";
        if (d.length > 5 && d[0] == '%' && d[1] == 'P' && d[2] == 'D' && d[3] == 'F') return "application/pdf";
        return null;
    }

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
