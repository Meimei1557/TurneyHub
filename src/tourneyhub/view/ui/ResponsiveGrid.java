package tourneyhub.view.ui;

import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Grid yang jumlah kolomnya menyesuaikan lebar jendela: lebar sel tidak pernah lebih kecil dari
 * {@code minCell}; jika tidak muat, sel turun ke baris berikutnya. Tinggi baris = sel tertinggi.
 */
public class ResponsiveGrid extends JPanel {
    private static final long serialVersionUID = 1L;

    private final int minCell;
    private final int maxCols;
    private final int gap;
    private int lastCols = -1;

    public ResponsiveGrid(int minCell, int maxCols, int gap) {
        super(null);
        this.minCell = minCell;
        this.maxCols = maxCols;
        this.gap = gap;
        setOpaque(false);
        setLayout(new GridLayoutManager());
    }

    private int colsFor(int width) {
        if (width <= 0) return maxCols;
        int c = (width + gap) / (minCell + gap);
        return Math.max(1, Math.min(maxCols, c));
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }

    private final class GridLayoutManager implements LayoutManager {
        @Override public void addLayoutComponent(String name, Component comp) { }
        @Override public void removeLayoutComponent(Component comp) { }

        private int visibleCount(Container p) {
            int n = 0;
            for (Component c : p.getComponents()) if (c.isVisible()) n++;
            return n;
        }

        private int cellHeight(Container p) {
            int h = 0;
            for (Component c : p.getComponents()) if (c.isVisible()) h = Math.max(h, c.getPreferredSize().height);
            return h;
        }

        @Override
        public Dimension preferredLayoutSize(Container p) {
            Insets in = p.getInsets();
            int n = visibleCount(p);
            if (n == 0) return new Dimension(0, 0);
            int width = p.getWidth() - in.left - in.right;
            int cols = colsFor(width);
            int rows = (n + cols - 1) / cols;
            int h = rows * cellHeight(p) + (rows - 1) * gap + in.top + in.bottom;
            return new Dimension(minCell * Math.min(cols, n) + gap * (Math.min(cols, n) - 1) + in.left + in.right, h);
        }

        @Override
        public Dimension minimumLayoutSize(Container p) {
            Dimension d = preferredLayoutSize(p);
            return new Dimension(minCell, d.height);
        }

        @Override
        public void layoutContainer(Container p) {
            Insets in = p.getInsets();
            int width = p.getWidth() - in.left - in.right;
            int cols = colsFor(width);
            if (cols != lastCols) {
                lastCols = cols;
                SwingUtilities.invokeLater(new Runnable() {
                    @Override public void run() { revalidate(); repaint(); }
                });
            }
            int cellW = (width - (cols - 1) * gap) / cols;
            int cellH = cellHeight(p);
            int i = 0;
            for (Component c : p.getComponents()) {
                if (!c.isVisible()) continue;
                int r = i / cols, col = i % cols;
                c.setBounds(in.left + col * (cellW + gap), in.top + r * (cellH + gap), cellW, cellH);
                i++;
            }
        }
    }
}
