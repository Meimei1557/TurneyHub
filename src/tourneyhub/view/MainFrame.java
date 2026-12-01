package tourneyhub.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import tourneyhub.controller.RegistrationController;
import tourneyhub.controller.TeamController;
import tourneyhub.controller.TournamentController;
import tourneyhub.view.ui.Theme;
import tourneyhub.view.ui.Ui;

/** Jendela utama: sidebar navigasi + area konten (CardLayout). */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final CardLayout cards = new CardLayout();
    private final JPanel stage = new JPanel(cards);
    private final List<NavButton> navButtons = new ArrayList<NavButton>();

    private final DashboardPanel dashboard;
    private final TournamentPanel tournamentPanel;
    private final TeamPanel teamPanel;
    private final RegistrationPanel registrationPanel;

    public MainFrame(TournamentController tc, TeamController teamC, RegistrationController rc) {
        super("TourneyHub - Aplikasi Pendaftaran Turnamen");
        dashboard = new DashboardPanel(tc, teamC, rc);
        tournamentPanel = new TournamentPanel(tc);
        teamPanel = new TeamPanel(teamC);
        registrationPanel = new RegistrationPanel(rc, tc, teamC);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1240, 720));
        setSize(1320, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);
        setLayout(new BorderLayout());

        stage.setBackground(Theme.BG);
        stage.add(dashboard, "dashboard");
        stage.add(tournamentPanel, "tournament");
        stage.add(teamPanel, "team");
        stage.add(registrationPanel, "registration");

        add(buildSidebar(), BorderLayout.WEST);
        add(stage, BorderLayout.CENTER);
        navigate("dashboard");
    }

    private void navigate(String key) {
        if ("dashboard".equals(key)) dashboard.refresh();
        if ("tournament".equals(key)) tournamentPanel.refresh();
        if ("team".equals(key)) teamPanel.refresh();
        if ("registration".equals(key)) registrationPanel.refresh();
        cards.show(stage, key);
        for (NavButton b : navButtons) b.setActive(b.key.equals(key));
    }

    private JComponent buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(235, 100));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(26, 18, 22, 18));

        side.add(new Logo());
        side.add(Box.createVerticalStrut(34));
        side.add(Ui.label("MENU", Theme.SMALL.deriveFont(java.awt.Font.BOLD), Theme.MUTED));
        side.add(Box.createVerticalStrut(10));

        side.add(nav("dashboard", "Dashboard", Theme.ACCENT));
        side.add(Box.createVerticalStrut(6));
        side.add(nav("tournament", "Turnamen", Theme.ACCENT_2));
        side.add(Box.createVerticalStrut(6));
        side.add(nav("team", "Tim", Theme.PINK));
        side.add(Box.createVerticalStrut(6));
        side.add(nav("registration", "Pendaftaran", Theme.WARN));

        side.add(Box.createVerticalGlue());
        side.add(Ui.label("TourneyHub v1.0", Theme.SMALL, Theme.MUTED));
        side.add(Box.createVerticalStrut(2));
        side.add(Ui.label("Proyek PBO  |  Java Swing + MVC", Theme.SMALL, Theme.MUTED));
        return side;
    }

    private NavButton nav(final String key, String text, Color tone) {
        NavButton b = new NavButton(key, text, tone);
        b.addActionListener(e -> navigate(key));
        navButtons.add(b);
        return b;
    }

    // ------------------------------------------------------------ komponen sidebar
    /** Logo teks bergradien dengan lambang kotak. */
    private static class Logo extends JComponent {
        private static final long serialVersionUID = 1L;
        Logo() {
            setPreferredSize(new Dimension(200, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(LEFT_ALIGNMENT);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setPaint(new GradientPaint(0, 0, Theme.ACCENT, 42, 42, Theme.PINK));
            g2.fillRoundRect(0, 2, 42, 42, 14, 14);
            g2.setColor(Color.WHITE);
            g2.setFont(new java.awt.Font(Theme.FAMILY, java.awt.Font.BOLD, 24));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("T", (42 - fm.stringWidth("T")) / 2, 2 + (42 - fm.getHeight()) / 2 + fm.getAscent());
            g2.setFont(new java.awt.Font(Theme.FAMILY, java.awt.Font.BOLD, 20));
            g2.setColor(Theme.TEXT);
            g2.drawString("Tourney", 54, 22);
            g2.setColor(Theme.ACCENT_2);
            g2.drawString("Hub", 54 + g2.getFontMetrics().stringWidth("Tourney"), 22);
            g2.setFont(Theme.SMALL);
            g2.setColor(Theme.MUTED);
            g2.drawString("Tournament Registration", 55, 38);
            g2.dispose();
        }
    }

    /** Tombol navigasi sidebar dengan penanda aktif. */
    private static class NavButton extends JButton {
        private static final long serialVersionUID = 1L;
        final String key;
        private final Color tone;
        private boolean active;
        private boolean hover;

        NavButton(String key, String text, Color tone) {
            super(text);
            this.key = key;
            this.tone = tone;
            setFont(Theme.BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setHorizontalAlignment(LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setPreferredSize(new Dimension(200, 46));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setActive(boolean a) { active = a; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            int w = getWidth(), h = getHeight();
            if (active || hover) {
                g2.setColor(active ? Theme.CARD_ALT : Theme.alpha(Theme.CARD_ALT, 120));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
            }
            if (active) {
                g2.setColor(tone);
                g2.fillRoundRect(0, 10, 4, h - 20, 4, 4);
            }
            g2.setColor(tone);
            g2.fillOval(20, h / 2 - 4, 8, 8);
            g2.setFont(getFont());
            g2.setColor(active ? Theme.TEXT : Theme.MUTED);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), 42, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
