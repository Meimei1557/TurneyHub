package tourneyhub.view;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import tourneyhub.controller.RegistrationController;
import tourneyhub.controller.TeamController;
import tourneyhub.controller.TournamentController;
import tourneyhub.model.Registration;
import tourneyhub.model.Tournament;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;
import tourneyhub.view.ui.Ui;
import tourneyhub.view.ui.Theme;

/** Halaman CRUD Pendaftaran: memilih Turnamen dan mengetik nama Tim secara manual. */
public class RegistrationPanel extends BaseCrudPanel {
    private static final long serialVersionUID = 1L;

    private final RegistrationController controller;
    private final TournamentController tournamentController;
    private final JComboBox<Tournament> fTournament = Ui.combo();
    private final JTextField fTeam = Ui.field();
    private final JComboBox<String> fStatus = Ui.combo();
    private final JTextField fNotes = Ui.field();

    public RegistrationPanel(RegistrationController controller,
                             TournamentController tournamentController,
                             TeamController teamController) { // parameter dipertahankan agar kompatibel dengan MainFrame
        super("Pendaftaran", "Daftarkan tim futsal ke kompetisi dan pantau status pembayarannya.",
                new String[] { "ID", "Turnamen", "Tim", "Tanggal Daftar", "Pembayaran", "Catatan" });
        this.controller = controller;
        this.tournamentController = tournamentController;
        init();
    }

    @Override
    protected void buildForm() {
        for (String s : Registration.STATUSES) fStatus.addItem(s);
        fTeam.setFont(Theme.BOLD); fTeam.setForeground(Theme.TEXT); fTeam.setBackground(Theme.CARD);
        fTournament.setFont(Theme.BOLD); fTournament.setForeground(Theme.TEXT); fTournament.setBackground(Theme.CARD);
        setFormHint("Satu tim hanya boleh daftar sekali per turnamen");
        addField("Turnamen", fTournament);
        fTeam.setToolTipText("Ketik nama tim secara manual");
        addField("Nama Tim", fTeam);
        addField("Status pembayaran", fStatus);
        addField("Catatan (opsional)", fNotes);
    }

    @Override
    protected void configureTable() {
        int[] w = { 40, 170, 130, 105, 110, 120 };
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setCellRenderer(new Ui.StatusRenderer());
    }

    /** Pilihan turnamen disegarkan; nama tim diisi manual oleh pengguna. */
    @Override
    protected void onRefresh() {
        Tournament selT = (Tournament) fTournament.getSelectedItem();
        fTournament.removeAllItems();
        for (Tournament t : tournamentController.findAll()) fTournament.addItem(t);
        if (selT != null) selectTournament(selT.getId());
    }

    @Override
    protected void loadRows(String keyword) {
        model.setRowCount(0);
        for (Registration r : controller.search(keyword)) {
            model.addRow(new Object[] {
                r.getId(), controller.tournamentName(r.getTournamentId()),
                controller.teamName(r), Validator.pretty(r.getRegisteredAt()),
                r.getPaymentStatus(), r.getNotes()
            });
        }
    }

    @Override
    protected void fillForm(int id) {
        Registration r = controller.find(id);
        if (r == null) return;
        selectTournament(r.getTournamentId());
        fTeam.setText(controller.teamName(r));
        fStatus.setSelectedItem(r.getPaymentStatus());
        fNotes.setText(r.getNotes());
    }

    @Override
    protected void clearFields() {
        if (fTournament.getItemCount() > 0) fTournament.setSelectedIndex(0);
        fTeam.setText("");
        fStatus.setSelectedIndex(0);
        fNotes.setText("");
    }

    @Override
    protected void save(Integer id) throws ValidationException {
        Tournament t = (Tournament) fTournament.getSelectedItem();
        String team = fTeam.getText().trim();
        String status = (String) fStatus.getSelectedItem();
        if (id == null) {
            controller.create(t, team, status, fNotes.getText());
        } else {
            controller.update(id, t, team, status, fNotes.getText());
        }
    }

    @Override
    protected void deleteData(int id) throws ValidationException {
        controller.delete(id);
    }

    private void selectTournament(int id) {
        for (int i = 0; i < fTournament.getItemCount(); i++) {
            if (fTournament.getItemAt(i).getId() == id) { fTournament.setSelectedIndex(i); return; }
        }
    }

}
