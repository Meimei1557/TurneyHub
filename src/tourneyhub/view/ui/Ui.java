package tourneyhub.view.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/** Pabrik komponen bertema + gaya tabel + dialog pesan. */
public final class Ui {
    private static final Color ZEBRA = new Color(0xF3F6F8);
    private static final Color SELECTED = new Color(0xFFDDB3);

    private Ui() { }

    // ------------------------------------------------------------ label
    public static JLabel label(String text, java.awt.Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    // ------------------------------------------------------------ input
    /** Text field membulat dengan highlight saat fokus. */
    public static class RoundField extends JTextField {
        private static final long serialVersionUID = 1L;
        private boolean focused;

        public RoundField() {
            setOpaque(false);
            setFont(Theme.BASE);
            setForeground(Theme.TEXT);
            setCaretColor(Theme.ACCENT);
            setSelectionColor(new Color(0xF7C28F));
            setSelectedTextColor(Color.WHITE);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(Theme.CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.setStroke(new java.awt.BasicStroke(Theme.STROKE));
            g2.setColor(focused ? Theme.ACCENT : Theme.BORDER);
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JTextField field() { return new RoundField(); }

    /** Kotak password dengan gaya yang sama seperti RoundField. */
    public static class RoundPassword extends javax.swing.JPasswordField {
        private static final long serialVersionUID = 1L;
        private boolean focused;

        public RoundPassword() {
            setOpaque(false);
            setFont(Theme.BASE);
            setForeground(Theme.TEXT);
            setCaretColor(Theme.ACCENT);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 42));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(Theme.CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
            g2.setStroke(new java.awt.BasicStroke(Theme.STROKE));
            g2.setColor(focused ? Theme.ACCENT : Theme.BORDER);
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static javax.swing.JPasswordField password() { return new RoundPassword(); }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> box = new JComboBox<T>();
        box.setFont(Theme.BASE);
        box.setBackground(Theme.CARD);
        box.setForeground(Theme.TEXT);
        box.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 2, true));
        box.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new javax.swing.plaf.basic.BasicArrowButton(
                        javax.swing.plaf.basic.BasicArrowButton.SOUTH,
                        Theme.CARD, Theme.CARD, Theme.ACCENT_D, Theme.CARD);
                b.setBorder(BorderFactory.createEmptyBorder());
                return b;
            }
        });
        box.setRenderer(new ListCellRenderer<Object>() {
            private final JLabel l = new JLabel();
            @Override
            public Component getListCellRendererComponent(JList<? extends Object> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                l.setOpaque(true);
                l.setFont(Theme.BASE);
                l.setText(value == null ? "" : value.toString());
                l.setBorder(new EmptyBorder(7, 10, 7, 10));
                l.setBackground(isSelected ? Theme.ACCENT : Theme.CARD_ALT);
                l.setForeground(isSelected ? Color.WHITE : Theme.TEXT);
                return l;
            }
        });
        box.setPreferredSize(new Dimension(200, 38));
        return box;
    }

    // ------------------------------------------------------------ tabel
    /**
     * Lebar kolom mengikuti isi sehingga teks tidak terpotong ("..."). Bila isi lebih lebar daripada kartu,
     * muncul scroll horizontal; bila lebih sempit, kolom direntangkan memenuhi kartu.
     */
    private static void installAutoFit(final JTable table) {
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        final Runnable fit = new Runnable() {
            @Override public void run() { fitColumns(table); }
        };
        table.getModel().addTableModelListener(e -> javax.swing.SwingUtilities.invokeLater(fit));
        table.addHierarchyListener(e -> javax.swing.SwingUtilities.invokeLater(fit));
        table.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentShown(java.awt.event.ComponentEvent e) { fit.run(); }
        });
        table.addAncestorListener(new javax.swing.event.AncestorListener() {
            @Override public void ancestorAdded(javax.swing.event.AncestorEvent e) {
                java.awt.Container p = table.getParent();
                if (p != null) p.addComponentListener(new java.awt.event.ComponentAdapter() {
                    @Override public void componentResized(java.awt.event.ComponentEvent ev) { fit.run(); }
                });
                fit.run();
            }
            @Override public void ancestorRemoved(javax.swing.event.AncestorEvent e) { }
            @Override public void ancestorMoved(javax.swing.event.AncestorEvent e) { }
        });
    }

    static void fitColumns(JTable table) {
        javax.swing.table.TableColumnModel cm = table.getColumnModel();
        int n = cm.getColumnCount();
        if (n == 0) return;
        int[] w = new int[n];
        int[] floor = new int[n];
        int total = 0;
        for (int c = 0; c < n; c++) {
            javax.swing.table.TableColumn col = cm.getColumn(c);
            Component hc = table.getTableHeader().getDefaultRenderer().getTableCellRendererComponent(
                    table, col.getHeaderValue(), false, false, -1, c);
            int max = hc.getPreferredSize().width + 8;
            for (int r = 0; r < table.getRowCount(); r++) {
                Component cc = table.prepareRenderer(table.getCellRenderer(r, c), r, c);
                max = Math.max(max, cc.getPreferredSize().width + 18);
            }
            w[c] = Math.min(Math.max(max, 48), 700);
            floor[c] = Math.min(w[c], hc.getPreferredSize().width + 8);
            total += w[c];
        }
        int avail = table.getParent() == null ? 0 : table.getParent().getWidth();
        if (avail > 0 && total > avail) {
            // terlalu lebar: kolom yang longgar (lebih lebar dari judulnya) dirapatkan agar tidak perlu geser samping
            int slack = 0;
            boolean keep = Boolean.TRUE.equals(table.getClientProperty("keepLastColumn"));
            if (keep) floor[n - 1] = w[n - 1];   // kolom Aksi tidak boleh dirapatkan
            for (int c = 0; c < n; c++) slack += w[c] - floor[c];
            int deficit = total - avail;
            if (slack > 0) {
                int cut = Math.min(deficit, slack);
                for (int c = 0; c < n; c++) w[c] -= (int) ((long) cut * (w[c] - floor[c]) / slack);
                total -= cut;
            }
        }
        if (avail > 0 && total > avail) {
            // masih terlalu lebar (jendela sempit): kolom Aksi dijaga utuh, kolom lain dipersempit proporsional
            boolean keepLast = Boolean.TRUE.equals(table.getClientProperty("keepLastColumn"));
            int shrinkable = 0;
            for (int c = 0; c < (keepLast ? n - 1 : n); c++) shrinkable += w[c];
            int deficit = total - avail;
            if (shrinkable > deficit + 60) {
                int sum = 0;
                for (int c = 0; c < (keepLast ? n - 1 : n); c++) {
                    w[c] -= (int) ((long) deficit * w[c] / shrinkable);
                    w[c] = Math.max(w[c], 40);
                }
                total = 0;
                for (int c = 0; c < n; c++) total += w[c];
            }
        }
        if (avail > total) {
            int extra = avail - total;
            for (int c = 0; c < n; c++) w[c] += extra * w[c] / total;
        }
        for (int c = 0; c < n; c++) {
            cm.getColumn(c).setMinWidth(0);
            cm.getColumn(c).setMaxWidth(Integer.MAX_VALUE);
            cm.getColumn(c).setPreferredWidth(w[c]);
            cm.getColumn(c).setWidth(w[c]);
        }
        table.revalidate();
    }

    public static void styleTable(JTable table) {
        table.setFont(Theme.BASE);
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.CARD);
        table.setRowHeight(46);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(Theme.TEXT);
        table.setFocusable(true);
        installAutoFit(table);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.GRID), new EmptyBorder(0, 12, 0, 12)));
                setFont(sel ? Theme.BOLD : Theme.BASE);
                setForeground(Theme.TEXT);
                setBackground(sel ? SELECTED : (row % 2 == 0 ? Theme.CARD : ZEBRA));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cell);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(100, 46));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, false, false, row, col);
                setText(v == null ? "" : v.toString());
                setFont(Theme.BOLD);
                setForeground(Color.WHITE);
                setBackground(Theme.SIDEBAR);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        });
    }

    /** Scroll "penuh tinggi": menampilkan seluruh isi (tabel tidak terpotong); yang digulir adalah halaman di luarnya. */
    public static JScrollPane scroll(JComponent view) {
        JScrollPane sp = new JScrollPane(view) {
            @Override public Dimension getPreferredSize() {
                Dimension d = super.getPreferredSize();
                Dimension v = getViewport().getView().getPreferredSize();
                int head = getColumnHeader() != null && getColumnHeader().getView() != null
                        ? getColumnHeader().getPreferredSize().height : 0;
                int bar = getHorizontalScrollBar().isVisible() ? 12 : 0;
                return new Dimension(d.width, v.height + head + bar + 2);
            }
        };
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.CARD);
        sp.setBackground(Theme.CARD);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(12, 12));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(12, 12));
        sp.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        sp.setWheelScrollingEnabled(false);   // roda mouse diteruskan ke halaman di luarnya
        return sp;
    }

    /** Scroll biasa (tinggi tetap, bisa digulir di dalamnya) untuk area yang memang harus mengikuti tinggi jendela. */
    public static JScrollPane scrollInner(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.CARD);
        sp.setBackground(Theme.CARD);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(12, 12));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(12, 12));
        return sp;
    }

    /** Halaman yang bisa digulir seluruhnya (lebar mengikuti jendela, tinggi mengikuti isi). */
    public static JScrollPane pageScroll(JComponent page) {
        class Holder extends javax.swing.JPanel implements javax.swing.Scrollable {
            Holder() { super(new java.awt.BorderLayout()); setOpaque(false); }
            public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
            public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) { return 28; }
            public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) { return Math.max(100, r.height - 60); }
            public boolean getScrollableTracksViewportWidth() { return true; }
            public boolean getScrollableTracksViewportHeight() {
                java.awt.Container p = getParent();
                return p instanceof javax.swing.JViewport && p.getHeight() > getPreferredSize().height;
            }
        }
        Holder h = new Holder();
        h.add(page, java.awt.BorderLayout.CENTER);
        JScrollPane sp = new JScrollPane(h);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setOpaque(false);
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(Theme.BG);
        sp.setBackground(Theme.BG);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(12, 12));
        sp.getVerticalScrollBar().setUnitIncrement(28);
        return sp;
    }

    /** Scrollbar tipis bergaya modern. */
    static class SlimScrollBarUI extends BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            thumbColor = Theme.BORDER;
            trackColor = Theme.CARD;
        }
        @Override protected JButton createDecreaseButton(int o) { return zero(); }
        @Override protected JButton createIncreaseButton(int o) { return zero(); }
        private JButton zero() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            return b;
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            g.setColor(Theme.CARD);
            g.fillRect(r.x, r.y, r.width, r.height);
        }
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(thumbColor);
            g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 8, 8);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ pill status
    /** Renderer sel berbentuk "pill" berwarna untuk kolom status. */
    public static class StatusRenderer extends JComponent implements TableCellRenderer {
        private static final long serialVersionUID = 1L;
        private String text = "";
        private Color rowBg = Theme.CARD;
        private Color tone = Theme.MUTED;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            text = v == null ? "" : v.toString();
            rowBg = sel ? SELECTED : (row % 2 == 0 ? Theme.CARD : ZEBRA);
            tone = toneOf(text);
            return this;
        }

        @Override
        public java.awt.Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(Theme.SMALL_BOLD);
            return new java.awt.Dimension(fm.stringWidth(text) + 26 + 24, 40);
        }

        public static Color toneOf(String s) {
            if ("Lunas".equals(s) || "Dibuka".equals(s)) return Theme.OK;
            if ("Berlangsung".equals(s)) return Theme.ACCENT_D;
            if ("Menunggu Verifikasi".equals(s)) return Theme.ACCENT;
            if ("Belum Bayar".equals(s) || "Penuh".equals(s)) return Theme.WARN;
            if ("Dibatalkan".equals(s)) return Theme.DANGER;
            return Theme.MUTED;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(Theme.GRID);
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            g2.setFont(Theme.SMALL_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(text) + 26;
            int h = 28;
            int x = 10;
            int y = (getHeight() - h) / 2;
            g2.setColor(Theme.alpha(tone, 40));
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setStroke(new java.awt.BasicStroke(2f));
            g2.setColor(tone);
            g2.drawRoundRect(x, y, w, h, h, h);
            g2.setColor(tone.darker().darker());
            g2.drawString(text, x + 13, y + (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ dialog
    public static void error(Component parent, String msg) {
        Dialogs.ask(parent, "Periksa Kembali", Dialogs.text(msg), "Mengerti", null, false);
    }

    public static void info(Component parent, String msg) {
        Dialogs.ask(parent, "Berhasil", Dialogs.text(msg), "OK", null, false);
    }

    public static boolean confirm(Component parent, String msg) {
        return Dialogs.ask(parent, "Konfirmasi", Dialogs.text(msg), "Ya, Lanjut", "Batal", false);
    }
}
