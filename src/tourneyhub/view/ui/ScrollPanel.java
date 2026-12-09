package tourneyhub.view.ui;

import java.awt.Dimension;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import javax.swing.JPanel;
import javax.swing.Scrollable;

/** Panel yang lebarnya selalu mengikuti viewport JScrollPane (hanya scroll vertikal). */
public class ScrollPanel extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;

    public ScrollPanel(LayoutManager layout) { super(layout); }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 20; }
    @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 100; }
    @Override public boolean getScrollableTracksViewportWidth() { return true; }
    @Override public boolean getScrollableTracksViewportHeight() { return false; }
}
