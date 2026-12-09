package tourneyhub.view.ui;

import java.awt.Dimension;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/** Panel transparan ber-WrapLayout yang menghitung ulang tingginya setiap kali lebarnya berubah. */
public class WrapPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private int lastWidth = -1;

    public WrapPanel(int align, int hgap, int vgap) {
        super(new WrapLayout(align, hgap, vgap));
        setOpaque(false);
    }

    @Override
    public void doLayout() {
        super.doLayout();
        if (getWidth() != lastWidth) {
            lastWidth = getWidth();
            SwingUtilities.invokeLater(new Runnable() {
                @Override public void run() { revalidate(); repaint(); }
            });
        }
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
    }
}
