package tourneyhub.view;

import javax.swing.JTextField;
import tourneyhub.controller.TeamController;
import tourneyhub.model.Team;
import tourneyhub.util.ValidationException;
import tourneyhub.view.ui.Ui;

/** Halaman CRUD Tim. */
public class TeamPanel extends BaseCrudPanel {
    private static final long serialVersionUID = 1L;

    private final TeamController controller;
    private final JTextField fName = Ui.field();
    private final JTextField fCaptain = Ui.field();
    private final JTextField fContact = Ui.field();
    private final JTextField fCampus = Ui.field();
    private final JTextField fMembers = Ui.field();

    private boolean adminView;

    public TeamPanel(TeamController controller, boolean admin) {
        super("Tim", "Data induk tim: kapten, kontak, dan jumlah pemain. Untuk mengikutkan tim ke turnamen, gunakan menu Pendaftaran.",
                new String[] { "ID", "Nama Tim", "Kapten", "Kontak", "Asal Tim / Instansi", "Anggota" });
        this.controller = controller;
        this.adminView = admin;
        init();
        if (!admin) setReadOnly();
    }

    @Override
    protected void buildForm() {
        setFormHint("Nama tim harus unik");
        addField("Nama tim", fName);
        addField("Nama kapten", fCaptain);
        addField("Kontak (WhatsApp)", fContact);
        addField("Asal tim / instansi", fCampus);
        addField("Jumlah pemain (maks. 10)", fMembers);
        clearFields();
    }

    @Override
    protected void configureTable() {
        int[] w = { 40, 130, 120, 115, 170, 70 };
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
    }

    @Override
    protected void loadRows(String keyword) {
        model.setRowCount(0);
        for (Team t : controller.search(keyword)) {
            model.addRow(new Object[] {
                t.getId(), t.getName(), t.getCaptain(), adminView ? t.getContact() : mask(t.getContact()),
                t.getCampus(), t.getMembers()
            });
        }
    }

    @Override
    protected void fillForm(int id) {
        Team t = controller.find(id);
        if (t == null) return;
        fName.setText(t.getName());
        fCaptain.setText(t.getCaptain());
        fContact.setText(t.getContact());
        fCampus.setText(t.getCampus());
        fMembers.setText(String.valueOf(t.getMembers()));
    }

    @Override
    protected void clearFields() {
        fName.setText("");
        fCaptain.setText("");
        fContact.setText("");
        fCampus.setText("");
        fMembers.setText("5");
    }

    @Override
    protected void save(Integer id) throws ValidationException {
        if (id == null) {
            controller.create(fName.getText(), fCaptain.getText(), fContact.getText(),
                    fCampus.getText(), fMembers.getText());
        } else {
            controller.update(id, fName.getText(), fCaptain.getText(), fContact.getText(),
                    fCampus.getText(), fMembers.getText());
        }
    }

    @Override
    protected void deleteData(int id) throws ValidationException {
        controller.delete(id);
    }

    /** Nomor kontak disamarkan untuk peserta (privasi): 0812****7801. */
    private static String mask(String phone) {
        if (phone == null || phone.length() < 8) return "****";
        return phone.substring(0, 4) + "****" + phone.substring(phone.length() - 4);
    }
}
