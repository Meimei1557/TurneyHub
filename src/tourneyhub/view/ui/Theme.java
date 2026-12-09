package tourneyhub.view.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.InputStream;
import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

/** Palet warna, font (Fira Sans, disertakan di proyek), dan pengaturan tampilan global. */
public final class Theme {
    // ---- warna (palet tetap: oranye + biru dongker + abu terang)
    public static final Color BG        = new Color(0xF1F3F5);
    public static final Color SIDEBAR   = new Color(0x142B3B);
    public static final Color SIDEBAR_2 = new Color(0x1F4057);
    public static final Color CARD      = new Color(0xFFFFFF);
    public static final Color CARD_ALT  = new Color(0xE6EBEF);
    /** Garis kartu / tombol / kolom isian (tebal 2 px). */
    public static final Color BORDER    = new Color(0x9FAFBA);
    /** Garis tipis pemisah baris tabel. */
    public static final Color GRID      = new Color(0xD3DCE2);
    public static final Color ACCENT    = new Color(0xF28C28);
    public static final Color ACCENT_D  = new Color(0xC96A0E);
    public static final Color ACCENT_2  = new Color(0x252D32);
    public static final Color PINK      = new Color(0xD97721);
    public static final Color DANGER    = new Color(0xB83A35);
    public static final Color WARN      = new Color(0xE6A23C);
    public static final Color OK        = new Color(0x2F855A);
    public static final Color TEXT      = new Color(0x1B2A35);
    public static final Color MUTED     = new Color(0x56656F);

    public static final float STROKE = 2f;

    // ---- font
    public static final String FAMILY;
    private static final Font EXTRA_BOLD;
    static {
        String family = "Segoe UI";
        Font extra = null;
        try {
            Font reg = load("FiraSans-Regular.ttf");
            Font bold = load("FiraSans-Bold.ttf");
            extra = load("FiraSans-ExtraBold.ttf");
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(reg);
            ge.registerFont(bold);
            family = reg.getFamily();
        } catch (Exception ex) {
            // font bawaan sistem dipakai bila font proyek gagal dimuat
        }
        FAMILY = family;
        EXTRA_BOLD = extra;
    }

    private static Font load(String name) throws Exception {
        InputStream in = Theme.class.getResourceAsStream("/tourneyhub/view/ui/fonts/" + name);
        try {
            return Font.createFont(Font.TRUETYPE_FONT, in);
        } finally {
            if (in != null) in.close();
        }
    }

    private static Font heavy(float size) {
        return EXTRA_BOLD != null ? EXTRA_BOLD.deriveFont(size) : new Font(FAMILY, Font.BOLD, Math.round(size));
    }

    public static final Font BASE    = new Font(FAMILY, Font.PLAIN, 14);
    public static final Font BOLD    = new Font(FAMILY, Font.BOLD, 14);
    public static final Font SMALL   = new Font(FAMILY, Font.PLAIN, 12);
    public static final Font SMALL_BOLD = new Font(FAMILY, Font.BOLD, 12);
    public static final Font H1      = heavy(30f);
    public static final Font H2      = new Font(FAMILY, Font.BOLD, 18);
    public static final Font BIG_NUM = heavy(34f);

    private Theme() { }

    /** Font judul besar (ExtraBold) dengan ukuran bebas. */
    public static Font display(float size) { return heavy(size); }

    public static void antialias(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    /** Dipanggil sekali di awal aplikasi agar komponen standar ikut tema. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai default jika gagal
        }
        UIManager.put("ComboBox.disabledForeground", new ColorUIResource(TEXT));   // mode Lihat tetap terbaca
        UIManager.put("ComboBox.disabledBackground", new ColorUIResource(CARD_ALT));
        UIManager.put("Panel.background", new ColorUIResource(BG));
        UIManager.put("OptionPane.background", new ColorUIResource(CARD));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXT));
        UIManager.put("OptionPane.messageFont", new FontUIResource(BASE));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(BOLD));
        UIManager.put("Button.font", new FontUIResource(BOLD));
        UIManager.put("Button.background", new ColorUIResource(CARD));
        UIManager.put("Button.foreground", new ColorUIResource(SIDEBAR));
        UIManager.put("Button.select", new ColorUIResource(CARD_ALT));
        UIManager.put("Button.focus", new ColorUIResource(ACCENT));
        UIManager.put("Label.foreground", new ColorUIResource(TEXT));
        UIManager.put("Label.font", new FontUIResource(BASE));
        UIManager.put("TextField.font", new FontUIResource(BASE));
        UIManager.put("ComboBox.font", new FontUIResource(BASE));
        UIManager.put("ComboBox.foreground", new ColorUIResource(TEXT));
        UIManager.put("ComboBox.background", new ColorUIResource(CARD));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(SIDEBAR));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(new Color(0xFFD9AE)));
        UIManager.put("Table.foreground", new ColorUIResource(TEXT));
        UIManager.put("Table.font", new FontUIResource(BASE));
        UIManager.put("ToolTip.background", new ColorUIResource(CARD_ALT));
        UIManager.put("ToolTip.foreground", new ColorUIResource(TEXT));
        UIManager.put("ToolTip.font", new FontUIResource(SMALL));
        UIManager.put("FileChooser.font", new FontUIResource(BASE));
        UIManager.put("List.font", new FontUIResource(BASE));
    }
}
