package tourneyhub.view;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import tourneyhub.controller.TournamentController;
import tourneyhub.model.Tournament;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;
import tourneyhub.view.ui.Ui;

/** Halaman CRUD Turnamen. */
public class TournamentPanel extends BaseCrudPanel {
    private static final long serialVersionUID = 1L;
    private static final String[] GAMES = { "Futsal" };

    private final TournamentController controller;
    private final JTextField fName = Ui.field();
    private final JComboBox<String> fGame = Ui.combo();
    private final JTextField fDate = Ui.field();
    private final JTextField fLocation = Ui.field();
    private final JTextField fQuota = Ui.field();
    private final JTextField fFee = Ui.field();
    private final javax.swing.JComboBox<String> fPhase = Ui.combo();

    public TournamentPanel(TournamentController controller, boolean admin) {
        super("Turnamen", "Kelola kompetisi futsal, lokasi, kuota tim, dan biaya pendaftaran.",
                new String[] { "ID", "Nama Turnamen", "Cabang", "Tanggal", "Terisi", "Biaya", "Status" });
        this.controller = controller;
        init();
        if (!admin) setReadOnly();
    }

    @Override
    protected void buildForm() {
        for (String g : GAMES) fGame.addItem(g);
        for (String p : tourneyhub.model.Tournament.PHASES) fPhase.addItem(p);
        setFormHint("Format tanggal: yyyy-MM-dd");
        addField("Nama turnamen", fName);
        addField("Cabang olahraga", fGame);
        addField("Tanggal", fDate);
        addField("Lokasi", fLocation);
        addField("Kuota tim", fQuota);
        addField("Biaya pendaftaran (Rp)", fFee);
        addField("Tahap turnamen (Pendaftaran / Berlangsung / Selesai)", fPhase);
        clearFields();
    }

    @Override
    protected void configureTable() {
        int[] w = { 40, 170, 110, 105, 70, 95, 95 };
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(6).setCellRenderer(new Ui.StatusRenderer());
    }

    @Override
    protected void loadRows(String keyword) {
        model.setRowCount(0);
        for (Tournament t : controller.search(keyword)) {
            model.addRow(new Object[] {
                t.getId(), t.getName(), t.getGame(), Validator.pretty(t.getDate()),
                controller.activeRegistrations(t.getId()) + " / " + t.getQuota(),
                Validator.rupiah(t.getFee()), controller.statusOf(t)
            });
        }
    }

    @Override
    protected void fillForm(int id) {
        Tournament t = controller.find(id);
        if (t == null) return;
        fName.setText(t.getName());
        boolean found = false;
        for (int i = 0; i < fGame.getItemCount(); i++) {
            if (fGame.getItemAt(i).equals(t.getGame())) found = true;
        }
        if (!found) fGame.addItem(t.getGame());
        fGame.setSelectedItem(t.getGame());
        fDate.setText(t.getDate().toString());
        fLocation.setText(t.getLocation());
        fQuota.setText(String.valueOf(t.getQuota()));
        fFee.setText(String.valueOf(t.getFee()));
        fPhase.setSelectedItem(t.getPhase());
    }

    @Override
    protected void clearFields() {
        fName.setText("");
        fGame.setSelectedIndex(0);
        fDate.setText(java.time.LocalDate.now().plusDays(14).toString());
        fLocation.setText("");
        fQuota.setText("16");
        fFee.setText("0");
        fPhase.setSelectedIndex(0);
    }

    @Override
    protected void save(Integer id) throws ValidationException {
        String game = "Futsal";
        if (id == null) {
            controller.create(fName.getText(), game, fDate.getText(), fLocation.getText(),
                    fQuota.getText(), fFee.getText(), (String) fPhase.getSelectedItem());
        } else {
            controller.update(id, fName.getText(), game, fDate.getText(), fLocation.getText(),
                    fQuota.getText(), fFee.getText(), (String) fPhase.getSelectedItem());
        }
    }

    @Override
    protected void deleteData(int id) throws ValidationException {
        controller.delete(id);
    }
}
