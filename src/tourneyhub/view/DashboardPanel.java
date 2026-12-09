package tourneyhub.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import tourneyhub.controller.RegistrationController;
import tourneyhub.controller.TeamController;
import tourneyhub.controller.TournamentController;
import tourneyhub.model.Registration;
import tourneyhub.model.Tournament;
import tourneyhub.util.Validator;
import tourneyhub.view.ui.RoundedPanel;
import tourneyhub.view.ui.Theme;
import tourneyhub.view.ui.Ui;

/** Halaman ringkasan: statistik, turnamen mendatang, dan pendaftaran terbaru. */
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final TournamentController tournaments;
    private final TeamController teams;
    private final RegistrationController registrations;
    private final tourneyhub.controller.AuthController auth;
    /** Isi dashboard: lebarnya mengikuti jendela, tingginya boleh lebih panjang sehingga bisa di-scroll. */
    private static final class Content extends JPanel implements javax.swing.Scrollable {
        private static final long serialVersionUID = 1L;
        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 24; }
        @Override public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) { return 120; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private final JPanel content = new Content();

    public DashboardPanel(TournamentController tournaments, TeamController teams,
                          RegistrationController registrations, tourneyhub.controller.AuthController auth) {
        super(new BorderLayout());
        this.auth = auth;
        this.tournaments = tournaments;
        this.teams = teams;
        this.registrations = registrations;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 2, 2, 2));
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        javax.swing.JScrollPane sp = Ui.scrollInner(content);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getViewport().setBackground(Theme.BG);
        sp.setBackground(Theme.BG);
        sp.getVerticalScrollBar().setUnitIncrement(24);
        sp.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        add(sp, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        content.removeAll();
        content.add(hero());
        content.add(Box.createVerticalStrut(20));
        content.add(stats());
        content.add(Box.createVerticalStrut(20));
        content.add(flowCard());
        content.add(Box.createVerticalStrut(20));
        JPanel lower = new JPanel(new GridLayout(1, 2, 20, 0));
        lower.setOpaque(false);
        lower.add(upcomingCard());
        lower.add(recentCard());
        lower.setAlignmentX(Component.LEFT_ALIGNMENT);
        lower.setPreferredSize(new Dimension(100, 420));
        lower.setMaximumSize(new Dimension(Integer.MAX_VALUE, 420));
        content.add(lower);
        content.revalidate();
        content.repaint();
    }

    // ------------------------------------------------------------ alur
    /** Kartu "Alur Turnamen": urutan langkah dari pendaftaran sampai juara. */
    private JComponent flowCard() {
        boolean admin = auth.isAdmin();
        String[][] steps = admin ? new String[][] {
            { "Buat Turnamen", "Menu Turnamen Futsal: isi data, tahap Pendaftaran." },
            { "Verifikasi Bayar", "Menu Pendaftaran: cek bukti, ubah status ke Lunas." },
            { "Mulai Turnamen", "Menu Bagan: tombol 1. Babak 1 dibuat otomatis." },
            { "Main & Isi Skor", "Tombol 3 (mulai main) lalu 4 (isi skor). Ulangi tiap babak." },
            { "Selesai & Juara", "Setelah Final, tombol 5. Juara tampil di bagan." } }
        : new String[][] {
            { "Pilih Turnamen", "Lihat menu Turnamen Futsal, pilih yang masih dibuka." },
            { "Daftar & Bayar", "Menu Pendaftaran Saya: isi data tim, unggah bukti bayar." },
            { "Tunggu Lunas", "Admin memverifikasi. Status berubah menjadi Lunas." },
            { "Pantau Bagan", "Menu Bagan: lihat lawan, jadwal, dan status pertandingan." },
            { "Klasemen & Juara", "Menu Skor & Klasemen: lihat poin dan juara." } };
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10), 30, Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));
        card.add(Ui.label("Alur Turnamen", Theme.H2, Theme.TEXT), BorderLayout.NORTH);
        JPanel row = new JPanel(new GridLayout(1, steps.length, 14, 0));
        row.setOpaque(false);
        for (int i = 0; i < steps.length; i++) {
            JPanel cell = new JPanel(new BorderLayout(10, 0));
            cell.setOpaque(false);
            final int n = i + 1;
            JComponent badge = new JComponent() {
                private static final long serialVersionUID = 1L;
                @Override protected void paintComponent(java.awt.Graphics g) {
                    java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                    Theme.antialias(g2);
                    g2.setColor(Theme.ACCENT);
                    g2.fillOval(0, 0, 34, 34);
                    g2.setColor(Theme.SIDEBAR);
                    g2.setFont(Theme.BOLD);
                    String t = String.valueOf(n);
                    java.awt.FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(t, (34 - fm.stringWidth(t)) / 2, (34 - fm.getHeight()) / 2 + fm.getAscent());
                    g2.dispose();
                }
            };
            badge.setPreferredSize(new Dimension(34, 34));
            JPanel left = new JPanel(new BorderLayout());
            left.setOpaque(false);
            left.add(badge, BorderLayout.NORTH);
            JLabel head = Ui.label(steps[i][0], Theme.BOLD, Theme.TEXT);
            javax.swing.JTextArea desc = new javax.swing.JTextArea(steps[i][1]);
            desc.setLineWrap(true);
            desc.setWrapStyleWord(true);
            desc.setEditable(false);
            desc.setFocusable(false);
            desc.setOpaque(false);
            desc.setBorder(null);
            desc.setFont(Theme.SMALL);
            desc.setForeground(Theme.MUTED);
            desc.setAlignmentX(Component.LEFT_ALIGNMENT);
            head.setAlignmentX(Component.LEFT_ALIGNMENT);
            JPanel txt = new JPanel();
            txt.setOpaque(false);
            txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
            txt.add(head);
            txt.add(Box.createVerticalStrut(2));
            txt.add(desc);
            cell.add(left, BorderLayout.WEST);
            cell.add(txt, BorderLayout.CENTER);
            row.add(cell);
        }
        card.add(row, BorderLayout.CENTER);
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        card.setPreferredSize(new Dimension(100, 150));
        return card;
    }

    // ------------------------------------------------------------ hero
    private JComponent hero() {
        RoundedPanel p = new RoundedPanel(new BorderLayout(), 34, Theme.SIDEBAR).stroke(Theme.SIDEBAR_2);
        p.setBorder(BorderFactory.createEmptyBorder(26, 32, 26, 32));
        p.setPreferredSize(new Dimension(100, 130));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.label((auth.isAdmin() ? "Halo, Admin " : "Halo, ") + auth.current().getFullName(), new java.awt.Font(Theme.FAMILY, java.awt.Font.BOLD, 26), Color.WHITE));
        text.add(Box.createVerticalStrut(6));
        text.add(Ui.label(auth.isAdmin() ? "Pusat pengelolaan kompetisi futsal, tim peserta, pendaftaran, dan skor." : "Daftarkan tim Anda, unggah bukti pembayaran, lalu pantau jadwal dan skor.",
                Theme.BASE, new Color(0xDCE5EA)));
        p.add(text, BorderLayout.CENTER);
        p.add(Ui.label(Validator.pretty(LocalDate.now()), Theme.H2, Color.WHITE), BorderLayout.EAST);
        return p;
    }

    // ------------------------------------------------------------ statistik
    private JComponent stats() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setPreferredSize(new Dimension(100, 112));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 112));

        int open = 0;
        for (Tournament t : tournaments.findAll()) {
            if ("Dibuka".equals(tournaments.statusOf(t))) open++;
        }
        row.add(statCard("Total Turnamen", String.valueOf(tournaments.findAll().size()), Theme.ACCENT));
        row.add(statCard("Turnamen Dibuka", String.valueOf(open), Theme.ACCENT));
        if (auth.isAdmin()) {
            row.add(statCard("Tim Terdaftar", String.valueOf(teams.findAll().size()), Theme.SIDEBAR));
            row.add(statCard("Pemasukan Lunas", Validator.rupiah(registrations.totalRevenue()), Theme.WARN));
        } else {
            int mine = 0, paid = 0;
            for (Registration r : registrations.findAll()) {
                if (Registration.DIBATALKAN.equals(r.getPaymentStatus())) continue;
                mine++;
                if (Registration.LUNAS.equals(r.getPaymentStatus())) paid++;
            }
            row.add(statCard("Pendaftaran Saya", String.valueOf(mine), Theme.SIDEBAR));
            row.add(statCard("Sudah Lunas", String.valueOf(paid), Theme.OK));
        }
        return row;
    }

    private JComponent statCard(String title, String value, Color tone) {
        RoundedPanel c = new RoundedPanel(new BorderLayout(), 30, Theme.CARD);
        c.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 14));
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(Ui.label(title.toUpperCase(), Theme.SMALL.deriveFont(java.awt.Font.BOLD), Theme.MUTED));
        box.add(Box.createVerticalStrut(8));
        JLabel num = Ui.label(value, value.length() > 7 ? Theme.display(24f) : Theme.BIG_NUM, Theme.TEXT);
        box.add(num);
        c.add(box, BorderLayout.CENTER);
        c.add(new Accent(tone), BorderLayout.SOUTH);
        return c;
    }

    /** Garis aksen kecil berwarna di bawah kartu statistik. */
    private static class Accent extends JComponent {
        private static final long serialVersionUID = 1L;
        private final Color tone;
        Accent(Color tone) { this.tone = tone; setPreferredSize(new Dimension(40, 6)); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(tone);
            g2.fillRoundRect(0, 0, 44, 5, 5, 5);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ turnamen mendatang
    private JComponent upcomingCard() {
        RoundedPanel card = listCard("Turnamen Mendatang");
        JPanel list = (JPanel) card.getClientProperty("list");

        List<Tournament> upcoming = new ArrayList<Tournament>();
        for (Tournament t : tournaments.findAll()) {
            if (!t.getDate().isBefore(LocalDate.now())) upcoming.add(t);
        }
        Collections.sort(upcoming, new Comparator<Tournament>() {
            @Override public int compare(Tournament a, Tournament b) { return a.getDate().compareTo(b.getDate()); }
        });
        if (upcoming.isEmpty()) list.add(empty("Belum ada turnamen mendatang."));
        int shown = 0;
        for (Tournament t : upcoming) {
            if (shown++ == 4) break;
            int filled = tournaments.activeRegistrations(t.getId());
            JPanel row = new JPanel(new BorderLayout(0, 6));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(Ui.label(t.getName(), Theme.BOLD, Theme.TEXT), BorderLayout.WEST);
            top.add(Ui.label(filled + " / " + t.getQuota() + " tim", Theme.SMALL, Theme.MUTED), BorderLayout.EAST);
            row.add(top, BorderLayout.NORTH);
            row.add(new QuotaBar(t.getQuota() == 0 ? 0 : (double) filled / t.getQuota()), BorderLayout.CENTER);
            row.add(Ui.label(t.getGame() + "  |  " + Validator.pretty(t.getDate()), Theme.SMALL, Theme.MUTED),
                    BorderLayout.SOUTH);
            list.add(row);
            list.add(Box.createVerticalStrut(12));
        }
        return card;
    }

    /** Bar progres kuota (hijau -> kuning -> merah saat hampir penuh). */
    private static class QuotaBar extends JComponent {
        private static final long serialVersionUID = 1L;
        private final double ratio;
        QuotaBar(double ratio) {
            this.ratio = Math.max(0, Math.min(1, ratio));
            setPreferredSize(new Dimension(100, 10));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            int h = 8, y = (getHeight() - h) / 2;
            g2.setColor(Theme.CARD_ALT);
            g2.fillRoundRect(0, y, getWidth(), h, h, h);
            Color c = ratio >= 1 ? Theme.DANGER : ratio >= 0.75 ? Theme.WARN : Theme.ACCENT;
            g2.setColor(c);
            g2.fillRoundRect(0, y, (int) (getWidth() * ratio), h, h, h);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ pendaftaran terbaru
    private JComponent recentCard() {
        RoundedPanel card = listCard(auth.isAdmin() ? "Pendaftaran Terbaru" : "Pendaftaran Saya");
        JPanel list = (JPanel) card.getClientProperty("list");

        List<Registration> all = registrations.findAll();
        Collections.reverse(all);
        if (all.isEmpty()) list.add(empty("Belum ada pendaftaran."));
        int shown = 0;
        for (Registration r : all) {
            if (shown++ == 5) break;
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            JPanel left = new JPanel();
            left.setOpaque(false);
            left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
            left.add(Ui.label(registrations.teamName(r), Theme.BOLD, Theme.TEXT));
            left.add(Ui.label(registrations.tournamentName(r.getTournamentId()), Theme.SMALL, Theme.MUTED));
            row.add(left, BorderLayout.WEST);
            row.add(Ui.label(r.getPaymentStatus(), Theme.BOLD, Ui.StatusRenderer.toneOf(r.getPaymentStatus())),
                    BorderLayout.EAST);
            list.add(row);
            list.add(Box.createVerticalStrut(10));
        }
        return card;
    }

    // ------------------------------------------------------------ util
    private RoundedPanel listCard(String title) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 32, Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(20, 24, 16, 24));
        card.add(Ui.label(title, Theme.H2, Theme.TEXT), BorderLayout.NORTH);
        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        card.add(list, BorderLayout.CENTER);
        card.putClientProperty("list", list);
        return card;
    }

    private JLabel empty(String text) {
        JLabel l = Ui.label(text, Theme.BASE, Theme.MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
