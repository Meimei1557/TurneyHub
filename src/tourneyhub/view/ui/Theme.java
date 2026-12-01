package tourneyhub.view.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

/** Palet warna, font, dan pengaturan tampilan global (tema gelap "neon arena"). */
public final class Theme {
    public static final Color BG        = new Color(0xF5F6F7);
    public static final Color SIDEBAR   = new Color(0x142B3B);
    public static final Color CARD      = new Color(0xFFFFFF);
    public static final Color CARD_ALT  = new Color(0xE9EDF0);
    public static final Color BORDER    = new Color(0xD7DEE3);
    public static final Color ACCENT    = new Color(0xF28C28);
    public static final Color ACCENT_2  = new Color(0x252D32);
    public static final Color PINK      = new Color(0xD97721);
    public static final Color DANGER    = new Color(0xB94A48);
    public static final Color WARN      = new Color(0xE6A23C);
    public static final Color OK        = new Color(0x2F855A);
    public static final Color TEXT      = new Color(0x252D32);
    public static final Color MUTED     = new Color(0x687782);

    public static final String FAMILY = "Segoe UI";
    public static final Font BASE    = new Font(FAMILY, Font.PLAIN, 13);
    public static final Font BOLD    = new Font(FAMILY, Font.BOLD, 13);
    public static final Font SMALL   = new Font(FAMILY, Font.PLAIN, 11);
    public static final Font H1      = new Font(FAMILY, Font.BOLD, 26);
    public static final Font H2      = new Font(FAMILY, Font.BOLD, 16);
    public static final Font BIG_NUM = new Font(FAMILY, Font.BOLD, 28);

    private Theme() { }

    public static void antialias(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    /** Dipanggil sekali di awal aplikasi agar dialog & komponen standar ikut bertema gelap. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai default jika gagal
        }
        UIManager.put("Panel.background", new ColorUIResource(BG));
        UIManager.put("OptionPane.background", new ColorUIResource(CARD));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXT));
        UIManager.put("OptionPane.messageFont", new FontUIResource(BASE));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(BOLD));
        UIManager.put("Button.background", new ColorUIResource(ACCENT));
        UIManager.put("Button.foreground", new ColorUIResource(Color.WHITE));
        UIManager.put("Button.select", new ColorUIResource(ACCENT.darker()));
        UIManager.put("Button.focus", new ColorUIResource(ACCENT));
        UIManager.put("Label.foreground", new ColorUIResource(TEXT));
        UIManager.put("ComboBox.foreground", new ColorUIResource(TEXT));
        UIManager.put("ComboBox.background", new ColorUIResource(CARD));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(ACCENT));
        UIManager.put("Table.foreground", new ColorUIResource(TEXT));
        UIManager.put("Table.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("ToolTip.background", new ColorUIResource(CARD_ALT));
        UIManager.put("ToolTip.foreground", new ColorUIResource(TEXT));
    }
}
