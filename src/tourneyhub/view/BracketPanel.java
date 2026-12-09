package tourneyhub.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import tourneyhub.controller.BracketController;
import tourneyhub.controller.TournamentController;
import tourneyhub.model.BracketMatch;
import tourneyhub.model.Tournament;
import tourneyhub.util.ValidationException;
import tourneyhub.view.ui.Dialogs;
import tourneyhub.view.ui.FlatButton;
import tourneyhub.view.ui.RoundedPanel;
import tourneyhub.view.ui.Theme;
import tourneyhub.view.ui.Ui;

/** Bagan pertandingan sistem gugur: kotak pertandingan dihubungkan garis ke babak berikutnya. */
public class BracketPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final TournamentController tournaments;
    private final BracketController controller;
    private final boolean admin;
    private final JComboBox<Tournament> tournament = Ui.combo();
    private final Board board = new Board();
    private final JLabel champion = Ui.label(" ", Theme.H2, Theme.ACCENT_D);
    private final JLabel phaseLabel = Ui.label(" ", Theme.BOLD, Theme.TEXT);
    private final JLabel stepsLabel = Ui.label(" ", Theme.SMALL_BOLD, Theme.MUTED);
    private boolean loading;

    public BracketPanel(TournamentController tournaments, BracketController controller, boolean admin) {
        super(new BorderLayout(0, 14));
        this.tournaments = tournaments;
        this.controller = controller;
        this.admin = admin;
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 2, 2, 2));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel title = Ui.label("Bagan Pertandingan", Theme.H1, Theme.TEXT);
        JLabel sub = Ui.label(admin
                ? "Ikuti urutan tombol 1 sampai 5. Klik kotak pertandingan untuk memilihnya."
                : "Susunan pertandingan dan skor tiap babak. Pemenang lolos ke babak berikutnya.",
                Theme.BASE, Theme.MUTED);
        title.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        heading.add(title);
        heading.add(Box.createVerticalStrut(4));
        heading.add(sub);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        controls.setOpaque(false);
        controls.setAlignmentX(LEFT_ALIGNMENT);
        tournament.setPreferredSize(new Dimension(280, 42));
        controls.add(Ui.label("TURNAMEN", Theme.SMALL_BOLD, Theme.TEXT));
        controls.add(tournament);
        controls.add(phaseLabel);
        controls.add(champion);
        heading.add(Box.createVerticalStrut(10));
        heading.add(controls);
        heading.add(Box.createVerticalStrut(4));
        heading.add(stepsLabel);
        if (admin) {
            JPanel flow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            flow.setOpaque(false);
            flow.setAlignmentX(LEFT_ALIGNMENT);
            FlatButton startT = new FlatButton("1. Mulai Turnamen", FlatButton.Kind.PRIMARY);
            FlatButton auto = new FlatButton("2. Bagan Babak Berikutnya", FlatButton.Kind.GHOST);
            FlatButton startM = new FlatButton("3. Mulai Pertandingan", FlatButton.Kind.GHOST);
            FlatButton edit = new FlatButton("4. Isi Skor / Atur", FlatButton.Kind.GHOST);
            FlatButton finish = new FlatButton("5. Selesaikan Turnamen", FlatButton.Kind.PRIMARY);
            startT.addActionListener(e -> startTournament());
            auto.addActionListener(e -> autoRound());
            startM.addActionListener(e -> startSelectedMatch());
            edit.addActionListener(e -> editSelected());
            finish.addActionListener(e -> finishTournament());
            flow.add(startT);
            flow.add(auto);
            flow.add(startM);
            flow.add(edit);
            flow.add(finish);
            JPanel extra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
            extra.setOpaque(false);
            extra.setAlignmentX(LEFT_ALIGNMENT);
            FlatButton add = new FlatButton("Tambah Manual", FlatButton.Kind.GHOST);
            FlatButton del = new FlatButton("Hapus Pertandingan", FlatButton.Kind.DANGER);
            add.addActionListener(e -> addManual());
            del.addActionListener(e -> deleteSelected());
            extra.add(add);
            extra.add(del);
            heading.add(flow);
            heading.add(extra);
        }
        add(heading, BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(new BorderLayout(), 32, Theme.CARD).clipChildren(true);
        card.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        card.add(Ui.scroll(board), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        tournament.addActionListener(e -> { if (!loading) loadBoard(); });
        board.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int id = board.select(e.getX(), e.getY());
                if (id > 0 && admin) editMatch(id);
            }
        });
        refresh();
    }

    public void refresh() {
        Tournament selected = (Tournament) tournament.getSelectedItem();
        loading = true;
        tournament.removeAllItems();
        for (Tournament t : tournaments.findAll()) tournament.addItem(t);
        if (selected != null) {
            for (int i = 0; i < tournament.getItemCount(); i++) {
                if (tournament.getItemAt(i).getId() == selected.getId()) tournament.setSelectedIndex(i);
            }
        }
        loading = false;
        loadBoard();
    }

    private void loadBoard() {
        Tournament t = (Tournament) tournament.getSelectedItem();
        List<BracketMatch> list = t == null ? new ArrayList<BracketMatch>() : controller.forTournament(t.getId());
        board.setData(list);
        String champ = t == null ? null : controller.champion(t.getId());
        champion.setText(champ == null ? " " : "   Juara: " + champ);
        String phase = t == null ? "" : t.getPhase();
        phaseLabel.setText(t == null ? " " : "Tahap: " + phase);
        String guide;
        if (t == null) guide = " ";
        else if (Tournament.PENDAFTARAN.equals(phase)) guide = "Pendaftaran masih dibuka. Bagan dibuat saat turnamen dimulai (hanya tim berstatus Lunas yang ikut).";
        else if (Tournament.BERLANGSUNG.equals(phase)) guide = "Turnamen berlangsung: mulai pertandingan, isi skor, lalu buat babak berikutnya sampai Final.";
        else guide = "Turnamen sudah selesai.";
        stepsLabel.setText(guide);
    }

    // ------------------------------------------------------------ aksi Admin
    private void startTournament() {
        Tournament t = (Tournament) tournament.getSelectedItem();
        if (t == null) { Ui.error(this, "Tambahkan turnamen terlebih dahulu."); return; }
        if (!Ui.confirm(this, "Mulai turnamen \"" + t.getName() + "\"?\nPendaftaran akan ditutup dan Babak 1 dibuat dari tim berstatus Lunas.")) return;
        try {
            Ui.info(this, controller.startTournament(t.getId()));
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
        }
        reload();
    }

    private void finishTournament() {
        Tournament t = (Tournament) tournament.getSelectedItem();
        if (t == null) { Ui.error(this, "Tambahkan turnamen terlebih dahulu."); return; }
        try {
            Ui.info(this, controller.finishTournament(t.getId()));
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
        }
        reload();
    }

    private void startSelectedMatch() {
        int id = board.getSelectedId();
        if (id <= 0) { Ui.error(this, "Klik salah satu kotak pertandingan pada bagan terlebih dahulu."); return; }
        try {
            controller.startMatch(id);
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
            return;
        }
        reload();
    }

    /** Muat ulang daftar turnamen (tahap berubah) lalu bagan. */
    private void reload() {
        refresh();
    }

    private void autoRound() {
        Tournament t = (Tournament) tournament.getSelectedItem();
        if (t == null) { Ui.error(this, "Tambahkan turnamen terlebih dahulu."); return; }
        try {
            Ui.info(this, controller.generateNextRound(t.getId()));
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
        }
        loadBoard();
    }

    private void addManual() {
        Tournament t = (Tournament) tournament.getSelectedItem();
        if (t == null) { Ui.error(this, "Tambahkan turnamen terlebih dahulu."); return; }
        JTextField round = Ui.field();
        round.setText("Babak 1");
        JTextField a = Ui.field();
        JTextField b = Ui.field();
        JPanel form = form(new String[] { "Nama babak", "Tim pertama", "Tim kedua" }, new JComponent[] { round, a, b });
        if (!Dialogs.ask(this, "Tambah Pertandingan", form, "Simpan", "Batal", false)) return;
        try {
            controller.add(t.getId(), round.getText(), a.getText(), b.getText());
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
            return;
        }
        loadBoard();
    }

    private void editSelected() {
        int id = board.getSelectedId();
        if (id <= 0) { Ui.error(this, "Klik salah satu kotak pertandingan pada bagan terlebih dahulu."); return; }
        editMatch(id);
    }

    private void editMatch(int id) {
        BracketMatch m = controller.find(id);
        if (m == null) return;
        JTextField round = Ui.field();
        round.setText(m.getRound());
        JTextField a = Ui.field();
        a.setText(m.getTeamAName());
        JTextField b = Ui.field();
        b.setText(m.getTeamBName());
        JTextField sa = Ui.field();
        sa.setText(m.isPlayed() ? String.valueOf(m.getScoreA()) : "");
        JTextField sb = Ui.field();
        sb.setText(m.isPlayed() ? String.valueOf(m.getScoreB()) : "");
        JTextField kick = Ui.field();
        kick.setText(m.getKickoff());
        JComboBox<String> st = Ui.combo();
        st.addItem(BracketMatch.BELUM);
        st.addItem(BracketMatch.LIVE);
        st.setSelectedItem(m.getStatus());
        JPanel form = form(new String[] { "Babak", "Tim pertama", "Tim kedua", "Jadwal (mis. 06 Des 14:00)",
                "Status (Belum Main / Berlangsung)", "Skor tim pertama", "Skor tim kedua (isi skor = selesai)" },
                new JComponent[] { round, a, b, kick, st, sa, sb });
        if (!Dialogs.ask(this, "Atur Pertandingan", form, "Simpan", "Batal", false)) return;
        try {
            controller.update(id, round.getText(), a.getText(), b.getText(), sa.getText(), sb.getText(),
                    (String) st.getSelectedItem(), kick.getText());
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
            return;
        }
        loadBoard();
    }

    private void deleteSelected() {
        int id = board.getSelectedId();
        if (id <= 0) { Ui.error(this, "Klik pertandingan yang ingin dihapus pada bagan."); return; }
        if (!Ui.confirm(this, "Hapus pertandingan yang dipilih?")) return;
        try {
            controller.delete(id);
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
            return;
        }
        loadBoard();
    }

    /** Form dua kolom (label di atas isian) agar dialog tidak terlalu tinggi. */
    private static JPanel form(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridLayout(0, 2, 18, 8));
        p.setOpaque(false);
        for (int i = 0; i < labels.length; i++) {
            JPanel cell = new JPanel(new BorderLayout(0, 4));
            cell.setOpaque(false);
            cell.add(Ui.label(labels[i].toUpperCase(), Theme.SMALL_BOLD, Theme.TEXT), BorderLayout.NORTH);
            cell.add(fields[i], BorderLayout.CENTER);
            p.add(cell);
        }
        if (labels.length % 2 == 1) { JPanel filler = new JPanel(); filler.setOpaque(false); p.add(filler); }
        p.setPreferredSize(new Dimension(620, ((labels.length + 1) / 2) * 76));
        return p;
    }

    // ------------------------------------------------------------ kanvas bagan
    private final class Board extends JComponent {
        private static final long serialVersionUID = 1L;
        private static final int CW = 270, CH = 118, GAP = 90, PAD = 28, TOP = 62, ROW = 146;

        private List<BracketMatch> data = new ArrayList<BracketMatch>();
        private final Map<Integer, Rectangle> hit = new HashMap<Integer, Rectangle>();
        private int selected = -1;

        Board() { setPreferredSize(new Dimension(900, 520)); }

        void setData(List<BracketMatch> list) {
            data = new ArrayList<BracketMatch>(list);
            data.sort(Comparator.comparingInt(BracketController::roundNo).thenComparingInt(BracketMatch::getId));
            selected = -1;
            int rounds = 1, first = 0;
            for (BracketMatch m : data) rounds = Math.max(rounds, BracketController.roundNo(m));
            for (BracketMatch m : data) if (BracketController.roundNo(m) == 1) first++;
            int h = Math.max(520, TOP + Math.max(1, first) * ROW + 40);
            setPreferredSize(new Dimension(PAD * 2 + rounds * CW + (rounds - 1) * GAP, h));
            revalidate();
            repaint();
        }

        int getSelectedId() { return selected; }

        int select(int x, int y) {
            for (Map.Entry<Integer, Rectangle> e : hit.entrySet()) {
                if (e.getValue().contains(x, y)) { selected = e.getKey(); repaint(); return selected; }
            }
            return -1;
        }

        private List<BracketMatch> round(int r) {
            List<BracketMatch> out = new ArrayList<BracketMatch>();
            for (BracketMatch m : data) if (BracketController.roundNo(m) == r) out.add(m);
            return out;
        }

        private int slot(int firstCount, int inRound) {
            return (int) Math.max(ROW, (firstCount * (double) ROW) / Math.max(1, inRound));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(Theme.CARD);
            g2.fillRect(0, 0, getWidth(), getHeight());
            hit.clear();
            if (data.isEmpty()) {
                g2.setFont(Theme.H2);
                g2.setColor(Theme.MUTED);
                g2.drawString(admin ? "Belum ada pertandingan. Klik \"1. Mulai Turnamen\" untuk membuat Babak 1."
                        : "Belum ada pertandingan untuk turnamen ini.", PAD, 56);
                g2.dispose();
                return;
            }
            int rounds = 1, first = 0;
            for (BracketMatch m : data) rounds = Math.max(rounds, BracketController.roundNo(m));
            for (BracketMatch m : data) if (BracketController.roundNo(m) == 1) first++;

            // 1) garis penghubung (digambar lebih dulu agar kotak berada di atasnya)
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int r = 1; r < rounds; r++) {
                List<BracketMatch> cur = round(r);
                List<BracketMatch> next = round(r + 1);
                if (next.isEmpty()) continue;
                int sc = slot(first, cur.size()), sn = slot(first, next.size());
                for (int i = 0; i < cur.size(); i++) {
                    int x = PAD + (r - 1) * (CW + GAP);
                    int y = TOP + i * sc + (sc - CH) / 2 + CH / 2;
                    int ty = TOP + Math.min(i / 2, next.size() - 1) * sn + (sn - CH) / 2 + CH / 2;
                    int elbow = x + CW + GAP / 2;
                    boolean won = BracketController.winnerOf(cur.get(i)) != null;
                    g2.setColor(won ? Theme.ACCENT_D : new Color(0x7F93A0));
                    g2.drawLine(x + CW, y, elbow, y);
                    g2.drawLine(elbow, y, elbow, ty);
                    g2.drawLine(elbow, ty, x + CW + GAP, ty);
                }
            }
            // 2) judul babak + kotak pertandingan
            for (int r = 1; r <= rounds; r++) {
                int x = PAD + (r - 1) * (CW + GAP);
                String title = r == rounds && round(r).size() == 1 && rounds > 1 ? "FINAL" : "BABAK " + r;
                g2.setFont(Theme.BOLD);
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(title) + 34;
                g2.setColor(Theme.SIDEBAR);
                g2.fillRoundRect(x, 14, tw, 32, 32, 32);
                g2.setColor(Color.WHITE);
                g2.drawString(title, x + 17, 14 + (32 - fm.getHeight()) / 2 + fm.getAscent());
                List<BracketMatch> list = round(r);
                int sc = slot(first, list.size());
                for (int i = 0; i < list.size(); i++) {
                    int y = TOP + i * sc + (sc - CH) / 2;
                    Rectangle rect = new Rectangle(x, y, CW, CH);
                    hit.put(list.get(i).getId(), rect);
                    card(g2, list.get(i), rect);
                }
            }
            g2.dispose();
        }

        private void card(Graphics2D g2, BracketMatch m, Rectangle r) {
            boolean sel = m.getId() == selected;
            g2.setColor(Theme.CARD);
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 26, 26);
            // baris status: jadwal di kiri, lencana status di kanan
            String st = m.getStatus();
            Color tone = BracketMatch.SELESAI.equals(st) ? Theme.OK : BracketMatch.LIVE.equals(st) ? Theme.ACCENT_D : Theme.MUTED;
            String badge = BracketMatch.LIVE.equals(st) ? "SEDANG MAIN" : BracketMatch.SELESAI.equals(st) ? "SELESAI" : "BELUM MAIN";
            g2.setFont(Theme.SMALL_BOLD);
            FontMetrics sf = g2.getFontMetrics();
            int bw = sf.stringWidth(badge) + 18;
            g2.setColor(Theme.alpha(tone, 40));
            g2.fillRoundRect(r.x + r.width - bw - 10, r.y + 7, bw, 22, 22, 22);
            g2.setColor(tone);
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(r.x + r.width - bw - 10, r.y + 7, bw, 22, 22, 22);
            g2.drawString(badge, r.x + r.width - bw - 1, r.y + 7 + (22 - sf.getHeight()) / 2 + sf.getAscent());
            g2.setColor(Theme.MUTED);
            String when = m.getKickoff().isEmpty() ? "Jadwal belum diisi" : m.getKickoff();
            while (when.length() > 3 && sf.stringWidth(when) > r.width - bw - 36) when = when.substring(0, when.length() - 2) + "…";
            g2.drawString(when, r.x + 16, r.y + 7 + (22 - sf.getHeight()) / 2 + sf.getAscent());
            String win = BracketController.winnerOf(m);
            for (int row = 0; row < 2; row++) {
                String name = row == 0 ? m.getTeamAName() : m.getTeamBName();
                int score = row == 0 ? m.getScoreA() : m.getScoreB();
                boolean isWin = win != null && win.equals(name);
                int ry = r.y + 34 + row * 40;
                if (isWin) {
                    g2.setColor(new Color(0xFFE3C2));
                    g2.fillRoundRect(r.x + 6, ry, r.width - 12, 38, 24, 24);
                }
                g2.setFont(isWin ? Theme.BOLD : Theme.BASE);
                g2.setColor(win != null && !isWin ? Theme.MUTED : Theme.TEXT);
                FontMetrics fm = g2.getFontMetrics();
                String n = name == null || name.isEmpty() ? "Menunggu pemenang" : name;
                while (n.length() > 3 && fm.stringWidth(n) > r.width - 86) n = n.substring(0, n.length() - 2) + "…";
                g2.drawString(n, r.x + 18, ry + (38 - fm.getHeight()) / 2 + fm.getAscent());
                g2.setColor(isWin ? Theme.ACCENT : Theme.CARD_ALT);
                g2.fillRoundRect(r.x + r.width - 56, ry + 4, 40, 30, 20, 20);
                g2.setFont(Theme.BOLD);
                g2.setColor(Theme.SIDEBAR);
                String sc = m.isPlayed() ? String.valueOf(score) : "-";
                g2.drawString(sc, r.x + r.width - 36 - g2.getFontMetrics().stringWidth(sc) / 2,
                        ry + 4 + (30 - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent());
            }
            g2.setStroke(new BasicStroke(sel ? 4f : Theme.STROKE));
            g2.setColor(sel ? Theme.ACCENT : (BracketMatch.LIVE.equals(st) ? Theme.ACCENT_D : Theme.BORDER));
            g2.drawRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 26, 26);
        }
    }
}
