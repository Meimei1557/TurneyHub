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
import javax.swing.JOptionPane;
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
    private static final Color ZEBRA = new Color(0xF1F3F5);
    private static final Color SELECTED = new Color(0x38566A);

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
            setBorder(new EmptyBorder(9, 12, 9, 12));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { focused = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { focused = false; repaint(); }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 38));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.antialias(g2);
            g2.setColor(Theme.CARD_ALT);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.setColor(focused ? Theme.ACCENT : Theme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JTextField field() { return new RoundField(); }

    public static <T> JComboBox<T> combo() {
        JComboBox<T> box = new JComboBox<T>();
        box.setFont(Theme.BASE);
        box.setBackground(Theme.CARD_ALT);
        box.setForeground(Theme.TEXT);
        box.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
        box.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new javax.swing.plaf.basic.BasicArrowButton(
                        javax.swing.plaf.basic.BasicArrowButton.SOUTH,
                        Theme.CARD_ALT, Theme.CARD_ALT, Theme.ACCENT, Theme.CARD_ALT);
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
    public static void styleTable(JTable table) {
        table.setFont(Theme.BASE);
        table.setForeground(Theme.TEXT);
        table.setBackground(Theme.CARD);
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(Color.WHITE);
        table.setFocusable(true);

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setFont(Theme.BASE);
                setForeground(sel ? Color.WHITE : Theme.TEXT);
                setBackground(sel ? SELECTED : (row % 2 == 0 ? Theme.CARD : ZEBRA));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cell);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(100, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, false, false, row, col);
                setText(v == null ? "" : v.toString().toUpperCase());
                setFont(Theme.SMALL.deriveFont(java.awt.Font.BOLD));
                setForeground(Theme.ACCENT);
                setBackground(Theme.SIDEBAR);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return this;
            }
        });
    }

    public static JScrollPane scroll(JComponent view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Theme.CARD);
        sp.setBackground(Theme.CARD);
        sp.getVerticalScrollBar().setUI(new SlimScrollBarUI());
        sp.getHorizontalScrollBar().setUI(new SlimScrollBarUI());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(10, 10));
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

        public static Color toneOf(String s) {
            if ("Lunas".equals(s) || "Dibuka".equals(s)) return Theme.OK;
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
            g2.setFont(Theme.SMALL.deriveFont(java.awt.Font.BOLD));
            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(text) + 24;
            int h = 24;
            int x = 10;
            int y = (getHeight() - h) / 2;
            g2.setColor(Theme.alpha(tone, 48));
            g2.fillRoundRect(x, y, w, h, h, h);
            g2.setColor(tone);
            g2.drawString(text, x + 12, y + (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // ------------------------------------------------------------ dialog
    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Periksa Kembali", JOptionPane.WARNING_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Berhasil", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        int r = JOptionPane.showConfirmDialog(parent, msg, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return r == JOptionPane.YES_OPTION;
    }
}
