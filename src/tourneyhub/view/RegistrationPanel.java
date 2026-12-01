package tourneyhub.view;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import tourneyhub.controller.RegistrationController;
import tourneyhub.controller.TeamController;
import tourneyhub.controller.TournamentController;
import tourneyhub.model.Registration;
import tourneyhub.model.Team;
import tourneyhub.model.Tournament;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;
import tourneyhub.view.ui.Ui;

/** Halaman CRUD Pendaftaran: memilih Tim dan Turnamen (relasi antar entitas). */
public class RegistrationPanel extends BaseCrudPanel {
    private static final long serialVersionUID = 1L;

    private final RegistrationController controller;
    private final TournamentController tournamentController;
    private final TeamController teamController;
    private final JComboBox<Tournament> fTournament = Ui.combo();
    private final JComboBox<Team> fTeam = Ui.combo();
    private final JComboBox<String> fStatus = Ui.combo();
    private final JTextField fNotes = Ui.field();

    public RegistrationPanel(RegistrationController controller,
                             TournamentController tournamentController,
                             TeamController teamController) {
        super("Pendaftaran", "Daftarkan tim ke turnamen dan pantau status pembayarannya.",
                new String[] { "ID", "Turnamen", "Tim", "Tgl Daftar", "Pembayaran", "Catatan" });
        this.controller = controller;
        this.tournamentController = tournamentController;
        this.teamController = teamController;
        init();
    }

    @Override
    protected void buildForm() {
        for (String s : Registration.STATUSES) fStatus.addItem(s);
        setFormHint("Satu tim hanya boleh daftar sekali per turnamen");
        addField("Turnamen", fTournament);
        addField("Tim", fTeam);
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

    /** Isi ulang pilihan combo agar selalu sinkron dengan halaman Turnamen & Tim. */
    @Override
    protected void onRefresh() {
        Tournament selT = (Tournament) fTournament.getSelectedItem();
        Team selTeam = (Team) fTeam.getSelectedItem();
        fTournament.removeAllItems();
        for (Tournament t : tournamentController.findAll()) fTournament.addItem(t);
        fTeam.removeAllItems();
        for (Team t : teamController.findAll()) fTeam.addItem(t);
        if (selT != null) selectTournament(selT.getId());
        if (selTeam != null) selectTeam(selTeam.getId());
    }

    @Override
    protected void loadRows(String keyword) {
        model.setRowCount(0);
        for (Registration r : controller.search(keyword)) {
            model.addRow(new Object[] {
                r.getId(), controller.tournamentName(r.getTournamentId()),
                controller.teamName(r.getTeamId()), Validator.pretty(r.getRegisteredAt()),
                r.getPaymentStatus(), r.getNotes()
            });
        }
    }

    @Override
    protected void fillForm(int id) {
        Registration r = controller.find(id);
        if (r == null) return;
        selectTournament(r.getTournamentId());
        selectTeam(r.getTeamId());
        fStatus.setSelectedItem(r.getPaymentStatus());
        fNotes.setText(r.getNotes());
    }

    @Override
    protected void clearFields() {
        if (fTournament.getItemCount() > 0) fTournament.setSelectedIndex(0);
        if (fTeam.getItemCount() > 0) fTeam.setSelectedIndex(0);
        fStatus.setSelectedIndex(0);
        fNotes.setText("");
    }

    @Override
    protected void save(Integer id) throws ValidationException {
        Tournament t = (Tournament) fTournament.getSelectedItem();
        Team team = (Team) fTeam.getSelectedItem();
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

    private void selectTeam(int id) {
        for (int i = 0; i < fTeam.getItemCount(); i++) {
            if (fTeam.getItemAt(i).getId() == id) { fTeam.setSelectedIndex(i); return; }
        }
    }
}
