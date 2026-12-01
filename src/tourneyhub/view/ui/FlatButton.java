package tourneyhub.view.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/** Tombol datar membulat dengan efek hover. */
public class FlatButton extends JButton {
    private static final long serialVersionUID = 1L;

    public enum Kind { PRIMARY, DANGER, GHOST }

    private final Kind kind;
    private boolean hover;

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.BOLD);
        setForeground(Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(fm.stringWidth(getText()) + 36, 38);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth(), h = getHeight();
        Color a, b;
        switch (kind) {
            case DANGER:
                a = hover ? Theme.DANGER.brighter() : Theme.DANGER;
                b = hover ? Theme.PINK.brighter() : Theme.PINK;
                break;
            case GHOST:
                a = hover ? Theme.CARD_ALT.brighter() : Theme.CARD_ALT;
                b = a;
                break;
            default:
                a = hover ? Theme.ACCENT.brighter() : Theme.ACCENT;
                b = hover ? new Color(0x4F8CFF).brighter() : new Color(0x4F8CFF);
        }
        g2.setPaint(new GradientPaint(0, 0, a, w, h, b));
        g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        if (kind == Kind.GHOST) {
            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
        }
        g2.setFont(getFont());
        g2.setColor(kind == Kind.GHOST ? Theme.TEXT : Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(getText())) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
