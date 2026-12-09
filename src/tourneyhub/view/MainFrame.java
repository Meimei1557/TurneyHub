package tourneyhub.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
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
import javax.swing.ImageIcon;
import javax.swing.JPanel;
import tourneyhub.controller.AppContext;
import tourneyhub.view.ui.FlatButton;
import tourneyhub.view.ui.RoundedPanel;
import tourneyhub.view.ui.Theme;
import tourneyhub.view.ui.Ui;

/** Jendela utama: sidebar navigasi + area konten (CardLayout). */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final CardLayout cards = new CardLayout();
    private final JPanel stage = new JPanel(cards);
    private final List<NavButton> navButtons = new ArrayList<NavButton>();

    private final AppContext ctx;
    private final Runnable onLogout;
    private final boolean admin;

    private final DashboardPanel dashboard;
    private final TournamentPanel tournamentPanel;
    private final TeamPanel teamPanel;
    private final RegistrationPanel registrationPanel;
    private final BracketPanel bracketPanel;
    private final StandingPanel standingPanel;
    private final AnnouncementPanel announcementPanel;
    private javax.swing.Timer idleTimer;
    private java.awt.event.AWTEventListener idleListener;
    private static final int IDLE_MS = 15 * 60 * 1000;   // logout otomatis setelah 15 menit tanpa aktivitas
    private final javax.swing.JLabel pageTitle = new javax.swing.JLabel(" ");

    public MainFrame(AppContext ctx, Runnable onLogout) {
        super("TourneyHub | Manajemen Turnamen Futsal");
        this.ctx = ctx;
        this.onLogout = onLogout;
        this.admin = ctx.auth.isAdmin();
        dashboard = new DashboardPanel(ctx.tournaments, ctx.teams, ctx.registrations, ctx.auth);
        tournamentPanel = new TournamentPanel(ctx.tournaments, admin);
        teamPanel = new TeamPanel(ctx.teams, admin);
        registrationPanel = new RegistrationPanel(ctx.registrations, ctx.tournaments, ctx.teams, admin);
        bracketPanel = new BracketPanel(ctx.tournaments, ctx.brackets, admin);
        standingPanel = new StandingPanel(ctx.tournaments, ctx.standings);
        announcementPanel = new AnnouncementPanel(ctx.announcements, admin);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        startIdleGuard();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowOpened(java.awt.event.WindowEvent e) { javax.swing.SwingUtilities.invokeLater(() -> warnDefaultPassword()); }
        });
        java.net.URL appIcon = MainFrame.class.getResource("/tourneyhub/view/ui/tourneyhub-icon.png");
        if (appIcon != null) setIconImage(new ImageIcon(appIcon).getImage());
        setMinimumSize(new Dimension(1040, 680));
        setSize(1280, 800);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(18, 0));
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        setContentPane(root);

        stage.setOpaque(false);
        stage.add(dashboard, "dashboard");
        stage.add(tourneyhub.view.ui.Ui.pageScroll(tournamentPanel), "tournament");
        stage.add(tourneyhub.view.ui.Ui.pageScroll(teamPanel), "team");
        stage.add(tourneyhub.view.ui.Ui.pageScroll(registrationPanel), "registration");
        stage.add(tourneyhub.view.ui.Ui.pageScroll(bracketPanel), "bracket");
        stage.add(tourneyhub.view.ui.Ui.pageScroll(standingPanel), "standing");
        stage.add(tourneyhub.view.ui.Ui.pageScroll(announcementPanel), "announcement");

        JPanel right = new JPanel(new BorderLayout(0, 14));
        right.setOpaque(false);
        right.add(buildNavbar(), BorderLayout.NORTH);
        right.add(stage, BorderLayout.CENTER);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(right, BorderLayout.CENTER);
        navigate("dashboard");
    }

    private static final java.util.Map<String, String> TITLES = new java.util.HashMap<String, String>();
    static {
        TITLES.put("dashboard", "Dashboard");
        TITLES.put("tournament", "Turnamen Futsal");
        TITLES.put("team", "Tim Peserta");
        TITLES.put("registration", "Pendaftaran");
        TITLES.put("bracket", "Bagan Pertandingan");
        TITLES.put("standing", "Skor & Klasemen");
        TITLES.put("announcement", "Pengumuman");
    }

    private void navigate(String key) {
        if ("dashboard".equals(key)) dashboard.refresh();
        if ("tournament".equals(key)) tournamentPanel.refresh();
        if ("team".equals(key)) teamPanel.refresh();
        if ("registration".equals(key)) registrationPanel.refresh();
        if ("bracket".equals(key)) bracketPanel.refresh();
        if ("standing".equals(key)) standingPanel.refresh();
        if ("announcement".equals(key)) announcementPanel.refresh();
        cards.show(stage, key);
        for (NavButton b : navButtons) b.setActive(b.key.equals(key));
        String t = TITLES.get(key);
        if (!admin && "registration".equals(key)) t = "Pendaftaran Saya";
        pageTitle.setText(t);
    }

    /** Navbar atas: judul halaman di kiri, identitas akun + tombol di kanan. Sejajar dengan sidebar. */
    private JComponent buildNavbar() {
        RoundedPanel bar = new RoundedPanel(new BorderLayout(), 36, Theme.CARD);
        bar.setBorder(BorderFactory.createEmptyBorder(0, 28, 0, 14));
        bar.setPreferredSize(new Dimension(100, 76));
        pageTitle.setFont(Theme.display(24f));
        pageTitle.setForeground(Theme.TEXT);
        bar.add(pageTitle, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 17));
        right.setOpaque(false);
        right.add(new UserChip(ctx.auth.current().getFullName(), ctx.auth.current().getRole()));
        FlatButton pw = new FlatButton("Ganti Password", FlatButton.Kind.GHOST);
        FlatButton out = new FlatButton("Keluar", FlatButton.Kind.PRIMARY);
        pw.addActionListener(e -> changePassword());
        out.addActionListener(e -> {
            if (Ui.confirm(this, "Keluar dari akun ini?")) { dispose(); onLogout.run(); }
        });
        right.add(pw);
        right.add(out);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** Sidebar melengkung dengan tinggi penuh; sisi atasnya sejajar dengan navbar. */
    private JComponent buildSidebar() {
        RoundedPanel side = new RoundedPanel(new BorderLayout(), 40, Theme.SIDEBAR).stroke(Theme.SIDEBAR_2);
        side.setPreferredSize(new Dimension(250, 100));
        side.setBorder(BorderFactory.createEmptyBorder(24, 18, 22, 18));
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));

        col.add(new Logo());
        col.add(Box.createVerticalStrut(30));
        col.add(Ui.label("MENU UTAMA", Theme.SMALL_BOLD, new Color(0xF7B36D)));
        col.add(Box.createVerticalStrut(10));

        col.add(nav("dashboard", "Dashboard"));
        col.add(Box.createVerticalStrut(6));
        col.add(nav("tournament", "Turnamen Futsal"));
        col.add(Box.createVerticalStrut(6));
        {
            col.add(nav("team", "Tim Peserta"));
            col.add(Box.createVerticalStrut(6));
        }
        col.add(nav("registration", admin ? "Pendaftaran" : "Pendaftaran Saya"));
        col.add(Box.createVerticalStrut(6));
        col.add(nav("bracket", "Bagan Pertandingan"));
        col.add(Box.createVerticalStrut(6));
        col.add(nav("standing", "Skor & Klasemen"));
        col.add(Box.createVerticalStrut(6));
        col.add(nav("announcement", "Pengumuman"));
        side.add(col, BorderLayout.NORTH);
        side.add(Ui.label("TourneyHub Futsal", Theme.SMALL, new Color(0xC7D1D8)), BorderLayout.SOUTH);
        return side;
    }

    /** Keamanan sesi: bila tidak ada aktivitas 15 menit, pop-up ditutup dan pengguna dikeluarkan. */
    private void startIdleGuard() {
        idleTimer = new javax.swing.Timer(IDLE_MS, e -> {
            for (java.awt.Window w : java.awt.Window.getWindows()) {
                if (w instanceof javax.swing.JDialog && w.isShowing()) w.dispose();
            }
            dispose();
            onLogout.run();
            javax.swing.SwingUtilities.invokeLater(() ->
                    Ui.info(null, "Sesi berakhir karena tidak ada aktivitas selama 15 menit.\nSilakan login kembali."));
        });
        idleTimer.setRepeats(false);
        idleListener = ev -> idleTimer.restart();
        java.awt.Toolkit.getDefaultToolkit().addAWTEventListener(idleListener,
                java.awt.AWTEvent.MOUSE_EVENT_MASK | java.awt.AWTEvent.KEY_EVENT_MASK | java.awt.AWTEvent.MOUSE_MOTION_EVENT_MASK);
        idleTimer.start();
    }

    @Override
    public void dispose() {
        if (idleTimer != null) idleTimer.stop();
        if (idleListener != null) java.awt.Toolkit.getDefaultToolkit().removeAWTEventListener(idleListener);
        super.dispose();
    }

    /** Peringatan bila akun Admin masih memakai password bawaan. */
    private void warnDefaultPassword() {
        if (admin && tourneyhub.util.PasswordUtil.verify("admin123", ctx.auth.current().getPasswordHash())) {
            Ui.info(this, "Anda masih memakai password bawaan (admin123).\nDemi keamanan, klik \"Ganti Password\" sekarang.");
        }
    }

    private void changePassword() {
        javax.swing.JPasswordField o = Ui.password(), n = Ui.password(), c = Ui.password();
        JPanel p = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        p.setOpaque(false);
        p.add(Ui.label("PASSWORD LAMA", Theme.SMALL_BOLD, Theme.TEXT)); p.add(o);
        p.add(Ui.label("PASSWORD BARU (MIN. 8, HURUF + ANGKA)", Theme.SMALL_BOLD, Theme.TEXT)); p.add(n);
        p.add(Ui.label("ULANGI PASSWORD BARU", Theme.SMALL_BOLD, Theme.TEXT)); p.add(c);
        if (!tourneyhub.view.ui.Dialogs.ask(this, "Ganti Password", p, "Simpan", "Batal", false)) return;
        try {
            ctx.auth.changePassword(new String(o.getPassword()), new String(n.getPassword()), new String(c.getPassword()));
            Ui.info(this, "Password berhasil diganti.");
        } catch (tourneyhub.util.ValidationException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private NavButton nav(final String key, String text) {
        NavButton b = new NavButton(key, text, Theme.ACCENT);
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
            java.net.URL logoUrl = MainFrame.class.getResource("/tourneyhub/view/ui/tourneyhub-icon.png");
            if (logoUrl != null) {
                g2.drawImage(new ImageIcon(logoUrl).getImage(), 0, 2, 42, 42, this);
            } else {
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 2, 42, 42, 12, 12);
                g2.setColor(Color.WHITE);
                g2.fillOval(8, 10, 26, 26);
                g2.setColor(Theme.SIDEBAR);
                g2.drawLine(21, 10, 21, 36);
                g2.drawLine(8, 23, 34, 23);
                g2.drawOval(8, 10, 26, 26);
            }
            g2.setFont(Theme.display(22f));
            g2.setColor(Color.WHITE);
            g2.drawString("TourneyHub", 54, 24);
            g2.setFont(Theme.SMALL_BOLD);
            g2.setColor(new Color(0xF7B36D));
            g2.drawString("FUTSAL TOURNAMENT", 55, 41);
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
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            setPreferredSize(new Dimension(200, 48));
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
            if (active) {
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            } else if (hover) {
                g2.setColor(Theme.SIDEBAR_2);
                g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            }
            g2.setColor(active ? Theme.SIDEBAR : new Color(0xF7B36D));
            g2.fillOval(20, h / 2 - 5, 10, 10);
            g2.setFont(getFont());
            g2.setColor(active ? Theme.SIDEBAR : Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), 44, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    /** Kapsul identitas akun di navbar: avatar inisial, nama, dan peran. */
    private static class UserChip extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String name;
        private final String role;
        UserChip(String name, String role) {
            this.name = name;
            this.role = role;
            setPreferredSize(new Dimension(Math.max(190, name.length() * 8 + 90), 42));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            int w = getWidth(), h = getHeight();
            g2.setColor(Theme.BG);
            g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            g2.setStroke(new java.awt.BasicStroke(Theme.STROKE));
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(1, 1, w - 3, h - 3, h - 2, h - 2);
            g2.setColor(Theme.SIDEBAR);
            g2.fillOval(5, 5, h - 10, h - 10);
            g2.setFont(Theme.BOLD);
            g2.setColor(Color.WHITE);
            String init = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(init, 5 + (h - 10 - fm.stringWidth(init)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.setColor(Theme.TEXT);
            g2.setFont(Theme.BOLD);
            g2.drawString(name, h + 2, 18);
            g2.setColor(Theme.ACCENT_D);
            g2.setFont(Theme.SMALL_BOLD);
            g2.drawString(role.toUpperCase(), h + 2, 34);
            g2.dispose();
        }
    }
}
