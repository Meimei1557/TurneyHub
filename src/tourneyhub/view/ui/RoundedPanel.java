package tourneyhub.view.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/** Panel dengan sudut sangat melengkung dan garis tepi tebal (2 px). Bisa memotong isi mengikuti lengkungan. */
public class RoundedPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final int arc;
    private Color fill;
    private Color gradientTo;
    private Color stroke = Theme.BORDER;
    private boolean clip;

    public RoundedPanel(LayoutManager layout, int arc, Color fill) {
        super(layout);
        this.arc = arc;
        this.fill = fill;
        setOpaque(false);
    }

    public RoundedPanel gradient(Color to) {
        this.gradientTo = to;
        return this;
    }

    public RoundedPanel stroke(Color c) {
        this.stroke = c;
        return this;
    }

    /** Isi (mis. tabel) ikut terpotong membulat mengikuti sudut kartu. */
    public RoundedPanel clipChildren(boolean on) {
        this.clip = on;
        return this;
    }

    public void setFill(Color c) {
        this.fill = c;
        repaint();
    }

    private Shape shape() {
        return new RoundRectangle2D.Float(1, 1, getWidth() - 3, getHeight() - 3, arc, arc);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        if (gradientTo != null) {
            g2.setPaint(new GradientPaint(0, 0, fill, getWidth(), getHeight(), gradientTo));
        } else {
            g2.setColor(fill);
        }
        g2.fill(shape());
        g2.dispose();
    }

    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        if (clip) g2.clip(shape());
        super.paintChildren(g2);
        g2.dispose();
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        g2.setStroke(new BasicStroke(Theme.STROKE));
        g2.setColor(stroke);
        g2.draw(shape());
        g2.dispose();
    }
}
