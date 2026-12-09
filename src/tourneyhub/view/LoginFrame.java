package tourneyhub.view;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import tourneyhub.controller.AppContext;
import tourneyhub.util.SeedData;
import tourneyhub.util.ValidationException;
import tourneyhub.view.ui.FlatButton;
import tourneyhub.view.ui.RoundedPanel;
import tourneyhub.view.ui.Theme;
import tourneyhub.view.ui.Ui;

/** Layar login: tab Masuk (Admin / User) dan Daftar Akun (akun baru otomatis berperan User). */
public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final AppContext ctx;
    private final Runnable onSuccess;
    private final CardLayout cards = new CardLayout();
    private final JPanel stack = new JPanel(cards);

    private final JTextField loginUser = Ui.field();
    private final JPasswordField loginPass = Ui.password();
    private final JTextField regUser = Ui.field();
    private final JTextField regName = Ui.field();
    private final JPasswordField regPass = Ui.password();
    private final JPasswordField regConfirm = Ui.password();

    public LoginFrame(AppContext ctx, Runnable onSuccess) {
        super("TourneyHub | Masuk");
        this.ctx = ctx;
        this.onSuccess = onSuccess;
        java.net.URL appIcon = LoginFrame.class.getResource("/tourneyhub/view/ui/tourneyhub-icon.png");
        if (appIcon != null) setIconImage(new ImageIcon(appIcon).getImage());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Theme.BG);
        JPanel root = new JPanel(new GridLayout(1, 2, 22, 0));
        root.setOpaque(false);
        root.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        setContentPane(root);
        setSize(920, 600);
        setMinimumSize(new Dimension(800, 560));
        setLocationRelativeTo(null);

        root.add(new BrandPanel());
        RoundedPanel card = new RoundedPanel(new BorderLayout(), 40, Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(30, 36, 26, 36));
        stack.setOpaque(false);
        stack.add(loginForm(), "login");
        stack.add(registerForm(), "register");
        card.add(stack, BorderLayout.CENTER);
        root.add(card);
    }

    /** Kartu biru terpisah dengan bentuk lengkung dekoratif. */
    private static class BrandPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        BrandPanel() {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(80, 38, 30, 30));
            java.net.URL url = LoginFrame.class.getResource("/tourneyhub/view/ui/tourneyhub-icon.png");
            if (url != null) {
                java.awt.Image img = new ImageIcon(url).getImage().getScaledInstance(76, 76, java.awt.Image.SCALE_SMOOTH);
                add(left(new JLabel(new ImageIcon(img))));
                add(Box.createVerticalStrut(18));
            }
            add(left(Ui.label("TourneyHub", Theme.display(38f), Color.WHITE)));
            add(left(Ui.label("MANAJEMEN TURNAMEN FUTSAL", Theme.SMALL_BOLD, new Color(0xF7B36D))));
            add(Box.createVerticalStrut(30));
            add(left(Ui.label("Admin: kelola turnamen, tim, skor.", Theme.BASE, Color.WHITE)));
            add(Box.createVerticalStrut(8));
            add(left(Ui.label("User: lihat jadwal, daftar tim, bukti bayar.", Theme.BASE, Color.WHITE)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            int w = getWidth(), h = getHeight(), arc = 40;
            Shape clip = new RoundRectangle2D.Float(0, 0, w, h, arc, arc);
            g2.setColor(Theme.SIDEBAR);
            g2.fill(clip);
            g2.setClip(clip);
            g2.setColor(Theme.SIDEBAR_2);
            g2.fillOval(w - 190, -110, 330, 330);
            g2.setColor(Theme.ACCENT);
            g2.fillOval(-110, h - 190, 280, 280);
            g2.setColor(new Color(0x142B3B));
            g2.fillOval(-60, h - 140, 190, 190);
            g2.setClip(null);
            g2.setStroke(new BasicStroke(Theme.STROKE));
            g2.setColor(Theme.ACCENT);
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc, arc));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static JComponent left(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private void field(JPanel p, String label, JComponent comp) {
        p.add(left(Ui.label(label.toUpperCase(), Theme.SMALL_BOLD, Theme.MUTED)));
        p.add(Box.createVerticalStrut(4));
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        p.add(left(comp));
        p.add(Box.createVerticalStrut(10));
    }

    private JPanel loginForm() {
        JPanel p = column();
        p.add(left(Ui.label("Masuk", Theme.H1, Theme.TEXT)));
        p.add(left(Ui.label("Gunakan akun Admin atau User.", Theme.BASE, Theme.MUTED)));
        p.add(Box.createVerticalStrut(18));
        field(p, "Username", loginUser);
        field(p, "Password", loginPass);
        FlatButton go = new FlatButton("Masuk", FlatButton.Kind.PRIMARY);
        go.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        go.addActionListener(e -> doLogin());
        loginPass.addActionListener(e -> doLogin());
        p.add(left(go));
        p.add(Box.createVerticalStrut(10));
        FlatButton toReg = new FlatButton("Belum punya akun? Daftar", FlatButton.Kind.GHOST);
        toReg.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        toReg.addActionListener(e -> cards.show(stack, "register"));
        p.add(left(toReg));
        p.add(Box.createVerticalStrut(14));
        p.add(left(Ui.label("<html>Admin bawaan: <b>" + SeedData.ADMIN_USER + "</b> / <b>"
                + SeedData.ADMIN_PASSWORD + "</b><br>Contoh User: <b>raka</b> / <b>raka2026</b></html>",
                Theme.SMALL, Theme.MUTED)));
        return p;
    }

    private JPanel registerForm() {
        JPanel p = column();
        p.add(left(Ui.label("Daftar Akun", Theme.H1, Theme.TEXT)));
        p.add(left(Ui.label("Akun baru otomatis berperan User.", Theme.BASE, Theme.MUTED)));
        p.add(Box.createVerticalStrut(14));
        field(p, "Nama lengkap", regName);
        field(p, "Username", regUser);
        field(p, "Password (min. 8, huruf + angka)", regPass);
        field(p, "Ulangi password", regConfirm);
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        FlatButton create = new FlatButton("Buat Akun", FlatButton.Kind.PRIMARY);
        create.addActionListener(e -> doRegister());
        FlatButton back = new FlatButton("Kembali", FlatButton.Kind.GHOST);
        back.addActionListener(e -> cards.show(stack, "login"));
        row.add(create);
        row.add(back);
        p.add(row);
        return p;
    }

    private void doLogin() {
        try {
            ctx.auth.login(loginUser.getText(), new String(loginPass.getPassword()));
            enter();
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private void doRegister() {
        try {
            ctx.auth.register(regUser.getText(), regName.getText(), new String(regPass.getPassword()),
                    new String(regConfirm.getPassword()));
            enter();
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private void enter() {
        dispose();
        onSuccess.run();
    }
}
