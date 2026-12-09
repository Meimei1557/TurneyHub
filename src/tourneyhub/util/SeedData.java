package tourneyhub.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import tourneyhub.controller.AppContext;
import tourneyhub.model.Announcement;
import tourneyhub.model.BracketMatch;
import tourneyhub.model.Registration;
import tourneyhub.model.Team;
import tourneyhub.model.Tournament;
import tourneyhub.model.User;

/**
 * Akun Admin bawaan, dan (bila demo_data=true) satu set data contoh yang saling sinkron:
 * setiap tim dimiliki satu akun peserta, pendaftaran terhubung ke tim + pemilik, status pembayaran sesuai
 * bukti, tahap turnamen sesuai bagan, dan skor bagan sesuai klasemen.
 *
 * Akun peserta: username = nama depan kapten (huruf kecil), password = username + "2026"
 * (contoh: raka / raka2026).
 */
public final class SeedData {
    public static final String ADMIN_USER = "admin";
    public static final String ADMIN_PASSWORD = "admin123";
    private static final String[] MONTHS = { "Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des" };

    private SeedData() { }

    public static void seedIfEmpty(AppContext c) {
        if (c.userDao.findByUsername(ADMIN_USER) == null) {
            c.userDao.insert(new User(0, ADMIN_USER, PasswordUtil.hash(ADMIN_PASSWORD), "Administrator", User.ADMIN));
        }
        if (!tourneyhub.db.Database.isDemoData()) return;   // bawaan: database bersih, hanya akun Admin
        if (!c.tournamentDao.findAll().isEmpty() || !c.teamDao.findAll().isEmpty()) return;

        LocalDate today = LocalDate.now();

        // ---- 8 tim, masing-masing dimiliki satu akun peserta (kapten) ----
        String[][] teams = {
            // tim, kapten, kontak, asal tim / instansi, jumlah pemain
            { "Garuda Futsal",    "Raka Pratama",    "081234567801", "Klub Futsal Nusantara",         "5" },
            { "Rajawali FC",      "Dinda Salsabila", "081234567802", "Akademi Futsal Garuda",         "6" },
            { "Satria Muda FC",   "Bima Saputra",    "081234567803", "Komunitas Futsal Bahari",       "6" },
            { "Bintang Timur FC", "Nadia Putri",     "081234567804", "Klub Futsal Nusantara",         "5" },
            { "Putra Arena FC",   "Fajar Nugroho",   "081234567805", "Klub Futsal Cendekia",          "7" },
            { "Elang Biru FC",    "Rizky Maulana",   "081234567806", "Universitas Nusa Bangsa",       "6" },
            { "Macan Kampus FC",  "Salsa Amelia",    "081234567807", "Politeknik Negeri Cakrawala",   "5" },
            { "Naga Sakti FC",    "Dimas Prakoso",   "081234567808", "SMA Negeri 1 Kota",             "6" }
        };
        Map<String, Team> teamByName = new HashMap<String, Team>();
        Map<String, User> ownerByTeam = new HashMap<String, User>();
        for (String[] t : teams) {
            String username = t[1].split(" ")[0].toLowerCase();
            User u = c.userDao.findByUsername(username);
            if (u == null) u = c.userDao.insert(new User(0, username, PasswordUtil.hash(username + "2026"), t[1], User.USER));
            Team team = c.teamDao.insert(new Team(0, t[0], t[1], t[2], t[3], Integer.parseInt(t[4])));
            teamByName.put(t[0], team);
            ownerByTeam.put(t[0], u);
        }

        // ---- 4 turnamen dengan tahap yang sesuai tanggalnya ----
        Tournament kejuaraan = tournament(c, "Kejuaraan Futsal Terbuka", today.minusDays(60), "GOR Kota", 8, 100000, Tournament.SELESAI);
        Tournament liga = tournament(c, "Liga Futsal Kampus", today, "Lapangan Futsal Kampus", 8, 200000, Tournament.BERLANGSUNG);
        Tournament cup = tournament(c, "TourneyHub Futsal Cup", today.plusDays(14), "GOR Futsal Utama", 8, 150000, Tournament.PENDAFTARAN);
        Tournament pemula = tournament(c, "Piala Futsal Pemula", today.plusDays(35), "GOR Serbaguna", 16, 0, Tournament.PENDAFTARAN);

        // ---- pendaftaran (Lunas / Menunggu selalu punya bukti bila biaya > 0) ----
        String[] all = { "Garuda Futsal", "Rajawali FC", "Satria Muda FC", "Bintang Timur FC",
                         "Putra Arena FC", "Elang Biru FC", "Macan Kampus FC", "Naga Sakti FC" };
        for (String n : all) {
            reg(c, kejuaraan, n, Registration.LUNAS, "", kejuaraan.getDate().minusDays(14), teamByName, ownerByTeam);
            reg(c, liga, n, Registration.LUNAS, "", today.minusDays(10), teamByName, ownerByTeam);
        }
        reg(c, cup, "Garuda Futsal", Registration.LUNAS, "Slot prioritas", today.minusDays(6), teamByName, ownerByTeam);
        reg(c, cup, "Rajawali FC", Registration.LUNAS, "", today.minusDays(5), teamByName, ownerByTeam);
        reg(c, cup, "Satria Muda FC", Registration.MENUNGGU, "Bukti transfer terlampir", today.minusDays(1), teamByName, ownerByTeam);
        reg(c, cup, "Bintang Timur FC", Registration.BELUM_BAYAR, "Akan transfer besok", today.minusDays(1), teamByName, ownerByTeam);
        reg(c, cup, "Elang Biru FC", Registration.DIBATALKAN, "Jadwal bentrok, mengundurkan diri", today.minusDays(3), teamByName, ownerByTeam);
        reg(c, pemula, "Macan Kampus FC", Registration.LUNAS, "Turnamen gratis", today.minusDays(2), teamByName, ownerByTeam);
        reg(c, pemula, "Naga Sakti FC", Registration.LUNAS, "Turnamen gratis", today.minusDays(2), teamByName, ownerByTeam);
        reg(c, pemula, "Putra Arena FC", Registration.LUNAS, "Turnamen gratis", today.minusDays(1), teamByName, ownerByTeam);

        // ---- bagan Kejuaraan (selesai): 8 tim -> 4 -> 2 -> final, juara Garuda Futsal ----
        LocalDate k = kejuaraan.getDate();
        match(c, kejuaraan, "Babak 1", "Garuda Futsal", "Putra Arena FC", 3, 1, when(k, 9, 0));
        match(c, kejuaraan, "Babak 1", "Rajawali FC", "Elang Biru FC", 2, 0, when(k, 10, 30));
        match(c, kejuaraan, "Babak 1", "Satria Muda FC", "Macan Kampus FC", 4, 2, when(k, 13, 0));
        match(c, kejuaraan, "Babak 1", "Bintang Timur FC", "Naga Sakti FC", 3, 2, when(k, 14, 30));
        match(c, kejuaraan, "Babak 2", "Garuda Futsal", "Rajawali FC", 3, 2, when(k.plusDays(1), 9, 0));
        match(c, kejuaraan, "Babak 2", "Satria Muda FC", "Bintang Timur FC", 1, 2, when(k.plusDays(1), 11, 0));
        match(c, kejuaraan, "Babak 3", "Garuda Futsal", "Bintang Timur FC", 4, 2, when(k.plusDays(2), 15, 0));

        // ---- bagan Liga (berlangsung hari ini): 2 selesai, 1 sedang main, 1 belum main ----
        match(c, liga, "Babak 1", "Garuda Futsal", "Naga Sakti FC", 3, 1, when(today, 9, 0));
        match(c, liga, "Babak 1", "Rajawali FC", "Macan Kampus FC", 3, 4, when(today, 10, 30));
        live(c, liga, "Babak 1", "Satria Muda FC", "Putra Arena FC", when(today, 13, 0));
        upcoming(c, liga, "Babak 1", "Bintang Timur FC", "Elang Biru FC", when(today, 15, 0));

        // ---- pengumuman ----
        announce(c, "Selamat datang di TourneyHub",
                "Daftarkan tim Anda lewat menu Pendaftaran Saya, lalu unggah foto bukti pembayaran. "
                + "Panitia memverifikasi paling lambat 1 x 24 jam.", today.minusDays(30));
        announce(c, "Aturan pertandingan",
                "Sistem gugur, tidak ada hasil seri (adu penalti bila imbang). "
                + "Peserta wajib hadir 30 menit sebelum jadwal dan membawa kartu identitas.", today.minusDays(14));
        announce(c, "Jadwal Liga Futsal Kampus hari ini",
                "Babak 1 dimulai pukul 09.00 di Lapangan Futsal Kampus. Pantau status pertandingan di menu Bagan Pertandingan.", today);
    }

    // ------------------------------------------------------------------ pembantu
    private static Tournament tournament(AppContext c, String name, LocalDate date, String place, int quota, long fee, String phase) {
        Tournament t = new Tournament(0, name, "Futsal", date, place, quota, fee);
        t.setPhase(phase);
        return c.tournamentDao.insert(t);
    }

    private static Registration reg(AppContext c, Tournament t, String team, String status, String notes, LocalDate date,
                                    Map<String, Team> teams, Map<String, User> owners) {
        Registration r = new Registration(0, t.getId(), team, date, status, notes);
        r.setTeamId(teams.get(team).getId());
        r.setOwnerId(owners.get(team).getId());
        r = c.registrationDao.insert(r);
        if (t.getFee() > 0 && (Registration.LUNAS.equals(status) || Registration.MENUNGGU.equals(status))) {
            User owner = owners.get(team);
            c.proofDao.save(r.getId(), "bukti-" + team.toLowerCase().replace(' ', '-') + ".png", "image/png",
                    receipt(owner.getFullName(), team, t, date), owner.getFullName());
        }
        return r;
    }

    private static void match(AppContext c, Tournament t, String round, String a, String b, int sa, int sb, String kickoff) {
        BracketMatch m = new BracketMatch(0, t.getId(), round, a, b, sa, sb, true);
        m.setStatus(BracketMatch.SELESAI);
        m.setKickoff(kickoff);
        c.bracketDao.insert(m);
    }

    private static void live(AppContext c, Tournament t, String round, String a, String b, String kickoff) {
        BracketMatch m = new BracketMatch(0, t.getId(), round, a, b, 0, 0, false);
        m.setStatus(BracketMatch.LIVE);
        m.setKickoff(kickoff);
        c.bracketDao.insert(m);
    }

    private static void upcoming(AppContext c, Tournament t, String round, String a, String b, String kickoff) {
        BracketMatch m = new BracketMatch(0, t.getId(), round, a, b, 0, 0, false);
        m.setKickoff(kickoff);
        c.bracketDao.insert(m);
    }

    private static void announce(AppContext c, String title, String content, LocalDate date) {
        c.announcementDao.insert(new Announcement(0, title, content, date, "Administrator"));
    }

    private static String when(LocalDate d, int hour, int minute) {
        return String.format("%02d %s %d, %02d:%02d", d.getDayOfMonth(), MONTHS[d.getMonthValue() - 1], d.getYear(), hour, minute);
    }

    /** Struk transfer contoh (nominal sesuai biaya turnamen) agar "Lihat Bukti" bisa dicoba. */
    private static byte[] receipt(String sender, String team, Tournament t, LocalDate date) {
        try {
            BufferedImage img = new BufferedImage(420, 260, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xF5F6F7));
            g.fillRect(0, 0, 420, 260);
            g.setColor(new Color(0xF28C28));
            g.fillRect(0, 0, 420, 54);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.BOLD, 20));
            g.drawString("BUKTI TRANSFER (CONTOH)", 20, 35);
            g.setColor(new Color(0x252D32));
            g.setFont(new Font("SansSerif", Font.PLAIN, 14));
            g.drawString("Penerima  : TourneyHub", 20, 88);
            g.drawString("Pengirim  : " + sender, 20, 114);
            g.drawString("Tim       : " + team, 20, 140);
            g.drawString("Turnamen  : " + t.getName(), 20, 166);
            g.drawString("Nominal   : " + Validator.rupiah(t.getFee()), 20, 192);
            g.drawString("Tanggal   : " + Validator.pretty(date) + "   Status: Berhasil", 20, 218);
            g.dispose();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            javax.imageio.ImageIO.write(img, "png", out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
