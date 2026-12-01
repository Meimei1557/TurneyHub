package tourneyhub.view.ui;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import javax.swing.JPanel;

/** Panel dengan sudut membulat, border tipis, dan opsi gradien. */
public class RoundedPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final int arc;
    private Color fill;
    private Color gradientTo;
    private Color stroke = Theme.BORDER;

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

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth(), h = getHeight();
        if (gradientTo != null) {
            g2.setPaint(new GradientPaint(0, 0, fill, w, h, gradientTo));
        } else {
            g2.setColor(fill);
        }
        g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);
        if (stroke != null) {
            g2.setColor(stroke);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
