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
    private final JPanel content = new JPanel();

    public DashboardPanel(TournamentController tournaments, TeamController teams,
                          RegistrationController registrations) {
        super(new BorderLayout());
        this.tournaments = tournaments;
        this.teams = teams;
        this.registrations = registrations;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        add(content, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        content.removeAll();
        content.add(hero());
        content.add(Box.createVerticalStrut(20));
        content.add(stats());
        content.add(Box.createVerticalStrut(20));
        JPanel lower = new JPanel(new GridLayout(1, 2, 20, 0));
        lower.setOpaque(false);
        lower.add(upcomingCard());
        lower.add(recentCard());
        lower.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(lower);
        content.revalidate();
        content.repaint();
    }

    // ------------------------------------------------------------ hero
    private JComponent hero() {
        RoundedPanel p = new RoundedPanel(new BorderLayout(), 26, new Color(0x5B3CF0)).gradient(new Color(0xE23C8B));
        p.setBorder(BorderFactory.createEmptyBorder(26, 32, 26, 32));
        p.setPreferredSize(new Dimension(100, 130));
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(Ui.label("Selamat datang di TourneyHub", new java.awt.Font(Theme.FAMILY, java.awt.Font.BOLD, 28), Color.WHITE));
        text.add(Box.createVerticalStrut(6));
        text.add(Ui.label("Satu tempat untuk mengelola turnamen, tim, dan pendaftaran. Siap mulai musim kompetisi?",
                Theme.BASE, new Color(0xFFE9F4)));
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
        row.add(statCard("Turnamen Dibuka", String.valueOf(open), Theme.ACCENT_2));
        row.add(statCard("Tim Terdaftar", String.valueOf(teams.findAll().size()), Theme.PINK));
        row.add(statCard("Pemasukan (Lunas)", Validator.rupiah(registrations.totalRevenue()), Theme.WARN));
        return row;
    }

    private JComponent statCard(String title, String value, Color tone) {
        RoundedPanel c = new RoundedPanel(new BorderLayout(), 20, Theme.CARD);
        c.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));
        JPanel box = new JPanel();
        box.setOpaque(false);
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(Ui.label(title.toUpperCase(), Theme.SMALL.deriveFont(java.awt.Font.BOLD), Theme.MUTED));
        box.add(Box.createVerticalStrut(8));
        JLabel num = Ui.label(value, value.length() > 9 ? Theme.H1 : Theme.BIG_NUM, Theme.TEXT);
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
            Color c = ratio >= 1 ? Theme.DANGER : ratio >= 0.75 ? Theme.WARN : Theme.ACCENT_2;
            g2.setColor(c);
            g2.fillRoundRect(0, y, (int) (getWidth() * ratio), h, h, h);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ pendaftaran terbaru
    private JComponent recentCard() {
        RoundedPanel card = listCard("Pendaftaran Terbaru");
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
            left.add(Ui.label(registrations.teamName(r.getTeamId()), Theme.BOLD, Theme.TEXT));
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
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 22, Theme.CARD);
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
