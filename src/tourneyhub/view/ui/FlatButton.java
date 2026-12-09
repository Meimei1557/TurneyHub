package tourneyhub.view.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/**
 * Tombol berbentuk pil dengan garis tebal 2 px dan teks tebal berkontras tinggi.
 * PRIMARY = oranye (teks biru tua), GHOST = putih bergaris, DANGER = merah.
 */
public class FlatButton extends JButton {
    private static final long serialVersionUID = 1L;

    public enum Kind { PRIMARY, GHOST, DANGER }

    private final Kind kind;
    private boolean hover;

    public FlatButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.BOLD);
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
        return new Dimension(fm.stringWidth(getText()) + 44, 42);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.antialias(g2);
        int w = getWidth(), h = getHeight();
        Color fill, line, text;
        boolean on = isEnabled();
        switch (kind) {
            case GHOST:
                fill = hover && on ? Theme.CARD_ALT : Theme.CARD;
                line = Theme.SIDEBAR;
                text = Theme.SIDEBAR;
                break;
            case DANGER:
                fill = hover && on ? Theme.DANGER.darker() : Theme.DANGER;
                line = Theme.DANGER.darker().darker();
                text = Color.WHITE;
                break;
            default:
                fill = hover && on ? new Color(0xFFA24D) : Theme.ACCENT;
                line = Theme.ACCENT_D;
                text = Theme.SIDEBAR;
        }
        if (!on) {
            fill = new Color(0xE3E8EC);
            line = new Color(0xB4C0C8);
            text = new Color(0x6B7A85);
        }
        float s = Theme.STROKE;
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, w - 1, h - 1, h, h);
        g2.setStroke(new BasicStroke(s));
        g2.setColor(line);
        g2.drawRoundRect(1, 1, w - 3, h - 3, h - 2, h - 2);
        g2.setFont(getFont());
        g2.setColor(text);
        FontMetrics fm = g2.getFontMetrics();
        int x = (w - fm.stringWidth(getText())) / 2;
        int y = (h - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}
