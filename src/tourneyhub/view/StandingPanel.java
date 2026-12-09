package tourneyhub.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import tourneyhub.controller.StandingController;
import tourneyhub.controller.TournamentController;
import tourneyhub.model.Tournament;
import tourneyhub.view.ui.RoundedPanel;
import tourneyhub.view.ui.Theme;
import tourneyhub.view.ui.Ui;

/** Skor & Klasemen: perhitungan poin tiap tim dari pertandingan yang sudah dimainkan di bagan. */
public class StandingPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final TournamentController tournaments;
    private final StandingController standings;
    private final JComboBox<Tournament> tournament = Ui.combo();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[] { "#", "Tim", "Main", "Menang", "Seri", "Kalah", "GM", "GK", "Selisih", "Poin" }, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel caption = Ui.label(" ", Theme.BASE, Theme.MUTED);
    private boolean loading;

    public StandingPanel(TournamentController tournaments, StandingController standings) {
        super(new BorderLayout(0, 16));
        this.tournaments = tournaments;
        this.standings = standings;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 2, 2, 2));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(Ui.label("Skor & Klasemen", Theme.H1, Theme.TEXT));
        heading.add(Box.createVerticalStrut(6));
        heading.add(Ui.label("Menang " + StandingController.POINT_WIN + " poin, seri "
                + StandingController.POINT_DRAW + " poin, kalah 0 poin. Dihitung otomatis dari skor di Bagan Pertandingan.",
                Theme.BASE, Theme.MUTED));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controls.setOpaque(false);
        tournament.setPreferredSize(new Dimension(280, 38));
        controls.add(Ui.label("TURNAMEN", Theme.SMALL.deriveFont(java.awt.Font.BOLD), Theme.TEXT));
        controls.add(tournament);
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(heading, BorderLayout.NORTH);
        top.add(controls, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        Ui.styleTable(table);
        table.setAutoCreateRowSorter(false);
        int[] w = { 40, 220, 60, 70, 55, 60, 50, 50, 70, 60 };
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        RoundedPanel card = new RoundedPanel(new BorderLayout(), 32, Theme.CARD).clipChildren(true);
        card.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        head.add(Ui.label("Tabel Peringkat", Theme.H2, Theme.TEXT), BorderLayout.WEST);
        head.add(caption, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);
        card.add(Ui.scroll(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        tournament.addActionListener(e -> { if (!loading) reload(); });
        refresh();
    }

    public void refresh() {
        Tournament selected = (Tournament) tournament.getSelectedItem();
        loading = true;
        tournament.removeAllItems();
        for (Tournament t : tournaments.findAll()) tournament.addItem(t);
        if (selected != null) {
            for (int i = 0; i < tournament.getItemCount(); i++) {
                if (tournament.getItemAt(i).getId() == selected.getId()) tournament.setSelectedIndex(i);
            }
        }
        loading = false;
        reload();
    }

    private void reload() {
        model.setRowCount(0);
        Tournament t = (Tournament) tournament.getSelectedItem();
        if (t == null) { caption.setText("Belum ada turnamen"); return; }
        List<StandingController.Row> rows = standings.table(t.getId());
        int rank = 1;
        for (StandingController.Row r : rows) {
            model.addRow(new Object[] { rank++, r.team, r.played, r.won, r.drawn, r.lost,
                r.goalsFor, r.goalsAgainst, (r.diff() > 0 ? "+" : "") + r.diff(), r.points });
        }
        caption.setText(rows.isEmpty() ? "Belum ada pertandingan" : rows.size() + " tim");
    }
}
