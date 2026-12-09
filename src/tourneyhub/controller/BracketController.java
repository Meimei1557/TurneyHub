package tourneyhub.controller;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import tourneyhub.dao.RegistrationDao;
import tourneyhub.dao.TournamentDao;
import tourneyhub.model.Tournament;
import tourneyhub.model.Registration;
import java.util.List;
import tourneyhub.dao.BracketDao;
import tourneyhub.model.BracketMatch;
import tourneyhub.util.ValidationException;

/** Controller bagan pertandingan: Admin mengelola, User hanya melihat. */
public class BracketController {
    private final BracketDao dao;
    private final AuthController auth;
    private final RegistrationDao regDao;
    private final TournamentDao tournamentDao;

    public BracketController(BracketDao dao, RegistrationDao regDao, TournamentDao tournamentDao, AuthController auth) {
        this.regDao = regDao;
        this.tournamentDao = tournamentDao;
        this.dao = dao;
        this.auth = auth;
    }

    public List<BracketMatch> forTournament(int tournamentId) {
        List<BracketMatch> out = new ArrayList<BracketMatch>();
        for (BracketMatch m : dao.findAll()) if (m.getTournamentId() == tournamentId) out.add(m);
        return out;
    }

    public BracketMatch find(int id) { return dao.findById(id); }

    public void add(int tournamentId, String round, String teamA, String teamB) throws ValidationException {
        auth.requireAdmin();
        String[] v = check(round, teamA, teamB);
        dao.insert(new BracketMatch(0, tournamentId, v[0], v[1], v[2], 0, 0, false));
    }

    public void update(int id, String round, String teamA, String teamB, String scoreA, String scoreB)
            throws ValidationException {
        BracketMatch m = dao.findById(id);
        update(id, round, teamA, teamB, scoreA, scoreB, m == null ? null : m.getStatus(), m == null ? "" : m.getKickoff());
    }

    /** Tahap turnamen dari sebuah pertandingan. */
    private String phaseOf(int tournamentId) {
        Tournament t = tournamentDao.findById(tournamentId);
        return t == null ? Tournament.PENDAFTARAN : t.getPhase();
    }

    /** Admin menekan "Mulai Pertandingan": status menjadi Berlangsung (LIVE). */
    public void startMatch(int id) throws ValidationException {
        auth.requireAdmin();
        BracketMatch m = dao.findById(id);
        if (m == null) throw new ValidationException("Pertandingan tidak ditemukan.");
        if (!Tournament.BERLANGSUNG.equals(phaseOf(m.getTournamentId()))) {
            throw new ValidationException("Turnamen belum dimulai. Klik \"Mulai Turnamen\" terlebih dahulu.");
        }
        if (m.isPlayed()) throw new ValidationException("Pertandingan ini sudah selesai.");
        m.setStatus(BracketMatch.LIVE);
        dao.update(m);
    }

    /** Memulai turnamen: pendaftaran ditutup, Babak 1 dibuat dari tim Lunas. */
    public String startTournament(int tournamentId) throws ValidationException {
        auth.requireAdmin();
        Tournament t = tournamentDao.findById(tournamentId);
        if (t == null) throw new ValidationException("Turnamen tidak ditemukan.");
        if (!Tournament.PENDAFTARAN.equals(t.getPhase())) {
            throw new ValidationException("Turnamen ini sudah " + t.getPhase().toLowerCase() + ".");
        }
        String msg = forTournament(tournamentId).isEmpty() ? generateNextRound(tournamentId) : "Bagan sudah ada.";
        t.setPhase(Tournament.BERLANGSUNG);
        tournamentDao.update(t);
        return "Turnamen dimulai. Pendaftaran ditutup.\n" + msg;
    }

    /** Menyelesaikan turnamen setelah final selesai dan juara diketahui. */
    public String finishTournament(int tournamentId) throws ValidationException {
        auth.requireAdmin();
        Tournament t = tournamentDao.findById(tournamentId);
        if (t == null) throw new ValidationException("Turnamen tidak ditemukan.");
        String champ = champion(tournamentId);
        if (champ == null) {
            throw new ValidationException("Turnamen belum bisa diselesaikan.\nSelesaikan semua pertandingan sampai Final terisi skornya.");
        }
        t.setPhase(Tournament.SELESAI);
        tournamentDao.update(t);
        return "Turnamen selesai. Juara: " + champ + ".";
    }

    /** Mengubah babak, tim, skor, status, dan jadwal. Skor kosong = pertandingan belum selesai. */
    public void update(int id, String round, String teamA, String teamB, String scoreA, String scoreB,
                       String status, String kickoff) throws ValidationException {
        auth.requireAdmin();
        BracketMatch m = dao.findById(id);
        if (m == null) throw new ValidationException("Pertandingan tidak ditemukan.");
        String[] v = check(round, teamA, teamB);
        String x = scoreA == null ? "" : scoreA.trim();
        String y = scoreB == null ? "" : scoreB.trim();
        boolean played = !x.isEmpty() || !y.isEmpty();
        int a = 0, b = 0;
        if (played) {
            try {
                a = Integer.parseInt(x);
                b = Integer.parseInt(y);
            } catch (NumberFormatException ex) {
                throw new ValidationException("Skor harus berupa angka (isi kedua kolom).");
            }
            if (a < 0 || b < 0 || a > 99 || b > 99) throw new ValidationException("Skor harus antara 0 dan 99.");
            if (a == b) throw new ValidationException("Sistem gugur tidak boleh seri. Hitung adu penalti sebagai pemenang.");
        }
        m.setRound(v[0]);
        m.setTeamAName(v[1]);
        m.setTeamBName(v[2]);
        m.setScoreA(a);
        m.setScoreB(b);
        m.setPlayed(played);
        m.setStatus(played ? BracketMatch.SELESAI : (BracketMatch.LIVE.equals(status) ? BracketMatch.LIVE : BracketMatch.BELUM));
        m.setKickoff(kickoff == null ? "" : kickoff.trim());
        dao.update(m);
    }

    public void delete(int id) throws ValidationException {
        auth.requireAdmin();
        dao.delete(id);
    }

    /** Nomor babak dari namanya ("Babak 2" -> 2). */
    public static int roundNo(BracketMatch m) {
        try {
            return Integer.parseInt(m.getRound().replaceAll("[^0-9]", ""));
        } catch (NumberFormatException ex) {
            return 1;
        }
    }

    /** Pemenang pertandingan yang sudah dimainkan; null bila belum. */
    public static String winnerOf(BracketMatch m) {
        if (!m.isPlayed()) return null;
        return m.getScoreA() > m.getScoreB() ? m.getTeamAName() : m.getTeamBName();
    }

    /** Juara = pemenang satu-satunya pertandingan di babak terakhir (bila sudah dimainkan). */
    public String champion(int tournamentId) {
        List<BracketMatch> list = forTournament(tournamentId);
        if (list.isEmpty()) return null;
        int last = 0;
        for (BracketMatch m : list) last = Math.max(last, roundNo(m));
        BracketMatch only = null;
        int n = 0;
        for (BracketMatch m : list) if (roundNo(m) == last) { only = m; n++; }
        return n == 1 ? winnerOf(only) : null;
    }

    /**
     * Membuat babak berikutnya otomatis. Babak 1: semua tim berstatus Lunas diacak.
     * Babak lanjutan: pemenang babak sebelumnya (tim tanpa lawan/bye ikut lolos).
     * @return ringkasan untuk ditampilkan
     */
    public String generateNextRound(int tournamentId) throws ValidationException {
        auth.requireAdmin();
        List<BracketMatch> existing = forTournament(tournamentId);
        List<String> alive = new ArrayList<String>();
        int round = 1;
        if (existing.isEmpty()) {
            for (Registration r : regDao.findAll()) {
                if (r.getTournamentId() == tournamentId && Registration.LUNAS.equals(r.getPaymentStatus())) {
                    alive.add(r.getTeamName());
                }
            }
            if (alive.size() < 2) {
                throw new ValidationException("Butuh minimal 2 tim berstatus Lunas di turnamen ini.\n"
                        + "Verifikasi pembayaran dahulu di menu Pendaftaran.");
            }
            Collections.shuffle(alive);
        } else {
            int last = 0;
            for (BracketMatch m : existing) last = Math.max(last, roundNo(m));
            round = last + 1;
            Set<String> losers = new HashSet<String>();
            List<String> ordered = new ArrayList<String>();
            for (BracketMatch m : existing) {
                if (!m.isPlayed()) {
                    if (roundNo(m) == last) {
                        throw new ValidationException("Masih ada pertandingan di Babak " + last
                                + " yang belum diisi skornya.");
                    }
                    continue;
                }
                String w = winnerOf(m);
                losers.add((w.equals(m.getTeamAName()) ? m.getTeamBName() : m.getTeamAName()).toLowerCase());
            }
            for (BracketMatch m : existing) {
                if (roundNo(m) != last) continue;
                String w = winnerOf(m);
                if (w != null) ordered.add(w);
            }
            Set<String> inLast = new HashSet<String>();
            for (BracketMatch m : existing) {
                if (roundNo(m) == last) {
                    inLast.add(m.getTeamAName().toLowerCase());
                    inLast.add(m.getTeamBName().toLowerCase());
                }
            }
            for (Registration r : regDao.findAll()) {   // tim bye: Lunas, belum kalah, tidak main di babak terakhir
                String n = r.getTeamName();
                if (r.getTournamentId() == tournamentId && Registration.LUNAS.equals(r.getPaymentStatus())
                        && !losers.contains(n.toLowerCase()) && !inLast.contains(n.toLowerCase())
                        && !ordered.contains(n)) ordered.add(n);
            }
            alive = ordered;
            if (alive.size() <= 1) {
                throw new ValidationException("Turnamen sudah selesai." + (alive.isEmpty() ? ""
                        : " Juara: " + alive.get(0) + "."));
            }
        }
        int made = 0;
        for (int i = 0; i + 1 < alive.size(); i += 2) {
            dao.insert(new BracketMatch(0, tournamentId, "Babak " + round, alive.get(i), alive.get(i + 1), 0, 0, false));
            made++;
        }
        String bye = alive.size() % 2 == 1 ? "\nTanpa lawan (lolos otomatis): " + alive.get(alive.size() - 1) : "";
        return made + " pertandingan Babak " + round + " dibuat. Klik kotak pertandingan untuk mengisi skor." + bye;
    }

    private static String[] check(String round, String a, String b) throws ValidationException {
        String r = round == null ? "" : round.trim();
        String ta = a == null ? "" : a.trim();
        String tb = b == null ? "" : b.trim();
        if (r.isEmpty()) throw new ValidationException("Nama babak harus diisi (contoh: Babak 1).");
        if (ta.isEmpty() || tb.isEmpty()) throw new ValidationException("Nama kedua tim harus diisi.");
        if (ta.equalsIgnoreCase(tb)) throw new ValidationException("Nama kedua tim harus berbeda.");
        return new String[] { r, ta, tb };
    }
}
