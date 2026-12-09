package tourneyhub.view;

import javax.swing.JComboBox;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import tourneyhub.controller.UserController;
import tourneyhub.model.User;
import tourneyhub.util.ValidationException;
import tourneyhub.view.ui.Ui;

/** Halaman Kelola Akun (khusus Admin). */
public class UserPanel extends BaseCrudPanel {
    private static final long serialVersionUID = 1L;

    private final UserController controller;
    private final JTextField fUsername = Ui.field();
    private final JTextField fName = Ui.field();
    private final JComboBox<String> fRole = Ui.combo();
    private final JPasswordField fPassword = Ui.password();

    public UserPanel(UserController controller) {
        super("Kelola Akun", "Tambah akun, ubah peran Admin / User, dan reset password pengguna.",
                new String[] { "ID", "Username", "Nama Lengkap", "Peran" });
        this.controller = controller;
        init();
    }

    @Override
    protected void buildForm() {
        fRole.addItem(User.USER);
        fRole.addItem(User.ADMIN);
        setFormHint("Kosongkan password saat mengubah bila tidak ingin diganti");
        addField("Username", fUsername);
        addField("Nama lengkap", fName);
        addField("Peran", fRole);
        addField("Password (reset)", fPassword);
    }

    @Override
    protected void configureTable() {
        int[] w = { 50, 160, 240, 100 };
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
    }

    @Override
    protected void loadRows(String keyword) {
        model.setRowCount(0);
        for (User u : controller.search(keyword)) {
            model.addRow(new Object[] { u.getId(), u.getUsername(), u.getFullName(), u.getRole() });
        }
    }

    @Override
    protected void fillForm(int id) {
        User u = controller.find(id);
        if (u == null) return;
        fUsername.setText(u.getUsername());
        fName.setText(u.getFullName());
        fRole.setSelectedItem(u.getRole());
        fPassword.setText("");
    }

    @Override
    protected void clearFields() {
        fUsername.setText("");
        fName.setText("");
        fRole.setSelectedItem(User.USER);
        fPassword.setText("");
    }

    @Override
    protected void save(Integer id) throws ValidationException {
        String pw = new String(fPassword.getPassword());
        String role = (String) fRole.getSelectedItem();
        if (id == null) controller.create(fUsername.getText(), fName.getText(), role, pw);
        else controller.update(id, fUsername.getText(), fName.getText(), role, pw);
    }

    @Override
    protected void deleteData(int id) throws ValidationException {
        controller.delete(id);
    }
}
