package tourneyhub.view.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyAdapter;
import java.awt.event.MouseAdapter;
import java.awt.image.BufferedImage;
import java.awt.image.BufferedImageOp;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import javax.swing.JComponent;
import javax.swing.JRootPane;
import javax.swing.RootPaneContainer;

/**
 * Latar belakang pop-up: jendela di belakang dialog difoto, diburamkan (blur), lalu diredupkan
 * sehingga perhatian pengguna tertuju ke dialog. Dipasang lewat glass pane jendela induk.
 */
public final class Backdrop {
    private Backdrop() { }

    private static final Runnable NOOP = new Runnable() {
        @Override public void run() { }
    };

    /** @return aksi untuk menghapus latar blur (panggil setelah dialog tertutup). */
    public static Runnable show(Window owner) {
        if (!(owner instanceof RootPaneContainer) || !owner.isShowing() || owner.getWidth() < 10) return NOOP;
        try {
            final JRootPane root = ((RootPaneContainer) owner).getRootPane();
            int w = root.getWidth();
            int h = root.getHeight();
            if (w < 10 || h < 10) return NOOP;

            // 1) foto isi jendela (tanpa glass pane)
            BufferedImage shot = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = shot.createGraphics();
            root.getLayeredPane().paint(g);
            g.dispose();

            // 2) blur: perkecil, kaburkan beberapa kali, lalu perbesar kembali
            BufferedImage blurred = blur(shot);

            final Component oldGlass = root.getGlassPane();
            final boolean oldVisible = oldGlass.isVisible();
            final Glass glass = new Glass(blurred);
            root.setGlassPane(glass);
            glass.setVisible(true);
            glass.repaint();
            return new Runnable() {
                @Override
                public void run() {
                    root.setGlassPane(oldGlass);
                    oldGlass.setVisible(oldVisible);
                    root.repaint();
                }
            };
        } catch (RuntimeException ex) {
            return NOOP; // blur hanyalah hiasan; jangan sampai menggagalkan dialog
        }
    }

    private static BufferedImage blur(BufferedImage src) {
        int sw = Math.max(1, src.getWidth() / 6);
        int sh = Math.max(1, src.getHeight() / 6);
        BufferedImage small = new BufferedImage(sw, sh, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = small.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, sw, sh, null);
        g.dispose();

        int n = 5;
        float[] k = new float[n * n];
        for (int i = 0; i < k.length; i++) k[i] = 1f / k.length;
        BufferedImageOp box = new ConvolveOp(new Kernel(n, n, k), ConvolveOp.EDGE_NO_OP, null);
        BufferedImage cur = small;
        for (int pass = 0; pass < 2; pass++) cur = box.filter(cur, null);

        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = out.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(cur, 0, 0, src.getWidth(), src.getHeight(), null);
        g2.dispose();
        return out;
    }

    /** Lapisan transparan yang menggambar hasil blur dan menahan klik ke jendela di belakangnya. */
    private static final class Glass extends JComponent {
        private static final long serialVersionUID = 1L;
        private final transient BufferedImage image;

        Glass(BufferedImage image) {
            this.image = image;
            setOpaque(false);
            addMouseListener(new MouseAdapter() { });
            addMouseMotionListener(new MouseAdapter() { });
            addKeyListener(new KeyAdapter() { });
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.drawImage(image, 0, 0, getWidth(), getHeight(), null);
            g.setColor(new Color(28, 12, 14, 128));
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
