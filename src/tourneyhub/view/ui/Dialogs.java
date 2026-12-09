package tourneyhub.view.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Dialog bertema (menggantikan JOptionPane) agar tombol dan tulisannya selalu jelas terbaca. */
public final class Dialogs {
    private Dialogs() { }

    /**
     * Menampilkan dialog dengan isi bebas. Mengembalikan true bila tombol utama ditekan.
     * @param cancelText null bila hanya ada satu tombol
     */
    public static boolean ask(Component parent, String title, JComponent body, String okText, String cancelText,
                              boolean danger) {
        return ask(parent, title, body, okText, cancelText, danger, null);
    }

    /**
     * Seperti ask, tetapi tombol utama menjalankan validasi dulu: bila mengembalikan pesan (bukan null),
     * dialog tetap terbuka dan pesan ditampilkan merah di dalam dialog.
     */
    public static boolean ask(Component parent, String title, JComponent body, String okText, String cancelText,
                              boolean danger, final java.util.function.Supplier<String> validator) {
        Window owner = parent == null ? null
                : (parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent));
        if (owner == null) {
            for (Window w : Window.getWindows()) if (w.isShowing() && w instanceof java.awt.Frame) { owner = w; break; }
        }
        final JDialog dialog = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        final boolean[] result = { false };

        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 16), 28, Theme.CARD);
        card.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));
        JLabel head = Ui.label(title, Theme.H2, Theme.TEXT);
        card.add(head, BorderLayout.NORTH);
        // Isi yang terlalu tinggi dibuat bisa di-scroll agar tombol selalu terlihat di layar.
        java.awt.Rectangle screen = (owner != null && owner.getGraphicsConfiguration() != null)
                ? owner.getGraphicsConfiguration().getBounds()
                : new java.awt.Rectangle(java.awt.Toolkit.getDefaultToolkit().getScreenSize());
        int maxBody = (int) (screen.height * 0.82) - 170;
        JComponent content = body;
        if (body.getPreferredSize().height > maxBody) {
            javax.swing.JScrollPane sp = Ui.scrollInner(body);
            sp.setHorizontalScrollBarPolicy(javax.swing.JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            sp.getVerticalScrollBar().setUnitIncrement(16);
            sp.setPreferredSize(new Dimension(body.getPreferredSize().width + 20, maxBody));
            content = sp;
        }
        card.add(content, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        if (cancelText != null) {
            FlatButton no = new FlatButton(cancelText, FlatButton.Kind.GHOST);
            no.addActionListener(e -> dialog.dispose());
            buttons.add(no);
        }
        FlatButton ok = new FlatButton(okText, danger ? FlatButton.Kind.DANGER : FlatButton.Kind.PRIMARY);
        final JLabel err = Ui.label(" ", Theme.BOLD, Theme.DANGER);
        ok.addActionListener(e -> {
            if (validator != null) {
                String msg = validator.get();
                if (msg != null) {
                    err.setText("<html><div style='width:360px'>" + msg.replace("&", "&amp;").replace("<", "&lt;")
                            .replace("\n", "<br>") + "</div></html>");
                    dialog.pack();
                    try { dialog.setShape(new java.awt.geom.RoundRectangle2D.Float(0, 0, dialog.getWidth(), dialog.getHeight(), 28, 28)); }
                    catch (RuntimeException ignored) { }
                    return;
                }
            }
            result[0] = true;
            dialog.dispose();
        });
        buttons.add(ok);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        if (validator != null) south.add(err, BorderLayout.NORTH);
        south.add(buttons, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.CARD);
        root.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        root.add(card);
        dialog.setContentPane(root);
        dialog.getRootPane().setDefaultButton(ok);
        dialog.pack();
        Dimension d = dialog.getSize();
        dialog.setMinimumSize(new Dimension(Math.max(d.width, 380), d.height));
        dialog.pack();
        try {
            dialog.setShape(new java.awt.geom.RoundRectangle2D.Float(0, 0, dialog.getWidth(), dialog.getHeight(), 28, 28));
        } catch (RuntimeException ignored) { /* platform tanpa dukungan bentuk jendela: tetap persegi */ }
        // letakkan tepat di tengah jendela utama (atau di tengah layar bila tidak ada)
        if (owner != null && owner.isShowing()) {
            java.awt.Rectangle ob = owner.getBounds();
            int x = ob.x + (ob.width - dialog.getWidth()) / 2;
            int y = ob.y + (ob.height - dialog.getHeight()) / 2;
            x = Math.max(screen.x, Math.min(x, screen.x + screen.width - dialog.getWidth()));
            y = Math.max(screen.y, Math.min(y, screen.y + screen.height - dialog.getHeight()));
            dialog.setLocation(x, y);
        } else {
            dialog.setLocationRelativeTo(null);
        }
        dialog.setAlwaysOnTop(true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        // Esc menutup dialog (sama seperti Batal)
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                javax.swing.KeyStroke.getKeyStroke(java.awt.event.KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        Blur blur = Blur.on(owner);
        try {
            dialog.setVisible(true);
        } finally {
            if (blur != null) blur.off();
        }
        return result[0];
    }

    /** Teks panjang yang otomatis dibungkus. */
    public static JComponent text(String message) {
        String html = "<html><div style='width:330px'>" + message.replace("&", "&amp;").replace("<", "&lt;")
                .replace("\n", "<br>") + "</div></html>";
        return Ui.label(html, Theme.BASE, Theme.TEXT);
    }

    /** Latar belakang di belakang pop-up dibuat buram (blur) lalu digelapkan sedikit. */
    private static final class Blur extends JComponent {
        private static final long serialVersionUID = 1L;
        private final java.awt.image.BufferedImage image;
        private final javax.swing.JRootPane root;
        private final Component oldGlass;
        private final boolean oldVisible;

        private Blur(javax.swing.JRootPane root, java.awt.image.BufferedImage image) {
            this.root = root;
            this.image = image;
            this.oldGlass = root.getGlassPane();
            this.oldVisible = oldGlass.isVisible();
        }

        static Blur on(Window owner) {
            if (!(owner instanceof javax.swing.RootPaneContainer) || !owner.isShowing()) return null;
            try {
                javax.swing.JRootPane root = ((javax.swing.RootPaneContainer) owner).getRootPane();
                int w = root.getWidth(), h = root.getHeight();
                if (w <= 0 || h <= 0) return null;
                java.awt.image.BufferedImage src = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D g = src.createGraphics();
                root.paint(g);
                g.dispose();
                java.awt.image.BufferedImage out = blur(src);
                Blur b = new Blur(root, out);
                b.addMouseListener(new java.awt.event.MouseAdapter() { });
                b.addKeyListener(new java.awt.event.KeyAdapter() { });
                root.setGlassPane(b);
                b.setVisible(true);
                return b;
            } catch (RuntimeException ex) {
                return null; // blur hanyalah hiasan; dialog tetap tampil
            }
        }

        void off() {
            setVisible(false);
            root.setGlassPane(oldGlass);
            oldGlass.setVisible(oldVisible);
            root.repaint();
        }

        /** Buramkan dengan mengecilkan lalu membesarkan gambar beberapa kali (cepat, tanpa library). */
        private static java.awt.image.BufferedImage blur(java.awt.image.BufferedImage src) {
            java.awt.image.BufferedImage cur = src;
            for (int i = 0; i < 3; i++) {
                int w = Math.max(1, cur.getWidth() / 2), h = Math.max(1, cur.getHeight() / 2);
                java.awt.image.BufferedImage small = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_RGB);
                java.awt.Graphics2D g = small.createGraphics();
                g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.drawImage(cur, 0, 0, w, h, null);
                g.dispose();
                cur = small;
            }
            java.awt.image.BufferedImage big = new java.awt.image.BufferedImage(src.getWidth(), src.getHeight(), java.awt.image.BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = big.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(cur, 0, 0, big.getWidth(), big.getHeight(), null);
            g.dispose();
            return big;
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
            g.setColor(new java.awt.Color(20, 43, 59, 110));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
