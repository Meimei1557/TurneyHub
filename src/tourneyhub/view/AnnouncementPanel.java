package tourneyhub.view;

import javax.swing.JTextArea;
import tourneyhub.controller.AnnouncementController;
import tourneyhub.model.Announcement;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;
import tourneyhub.view.ui.Ui;

/** Halaman Pengumuman: Admin menulis, peserta membaca. */
public class AnnouncementPanel extends BaseCrudPanel {
    private static final long serialVersionUID = 1L;

    private final AnnouncementController controller;
    private final javax.swing.JTextField fTitle = Ui.field();
    private final JTextArea fContent = new JTextArea(6, 20);

    public AnnouncementPanel(AnnouncementController controller, boolean admin) {
        super("Pengumuman", admin
                ? "Tulis informasi untuk semua peserta: jadwal, aturan, atau perubahan lokasi."
                : "Informasi resmi dari panitia turnamen.",
                new String[] { "ID", "Tanggal", "Judul", "Penulis" });
        this.controller = controller;
        init();
        if (!admin) {
            setDetailOnly("Isi Pengumuman");
            fTitle.setEditable(false);
            fContent.setEditable(false);
        }
    }

    @Override
    protected void buildForm() {
        setFormHint("Pilih pengumuman di tabel untuk membaca isinya");
        fContent.setLineWrap(true);
        fContent.setWrapStyleWord(true);
        fContent.setFont(tourneyhub.view.ui.Theme.BASE);
        fContent.setForeground(tourneyhub.view.ui.Theme.TEXT);
        fContent.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10));
        javax.swing.JScrollPane sp = new javax.swing.JScrollPane(fContent);
        sp.setBorder(javax.swing.BorderFactory.createLineBorder(tourneyhub.view.ui.Theme.BORDER, 2));
        sp.setPreferredSize(new java.awt.Dimension(100, 260));
        sp.setMinimumSize(new java.awt.Dimension(100, 260));
        sp.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 260));
        sp.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
        addField("Judul", fTitle);
        addField("Isi pengumuman", sp);
        clearFields();
    }

    @Override
    protected void configureTable() {
        table.getColumnModel().getColumn(0).setMaxWidth(50);
    }

    @Override
    protected void loadRows(String keyword) {
        model.setRowCount(0);
        for (Announcement a : controller.search(keyword)) {
            model.addRow(new Object[] {
                a.getId(), Validator.pretty(a.getCreatedAt()), a.getTitle(), a.getAuthor()
            });
        }
    }

    @Override
    protected void fillForm(int id) {
        Announcement a = controller.find(id);
        if (a == null) return;
        fTitle.setText(a.getTitle());
        fContent.setText(a.getContent());
        fContent.setCaretPosition(0);
    }

    @Override
    protected void clearFields() {
        fTitle.setText("");
        fContent.setText("");
    }

    @Override
    protected void save(Integer id) throws ValidationException {
        if (id == null) controller.create(fTitle.getText(), fContent.getText());
        else controller.update(id, fTitle.getText(), fContent.getText());
    }

    @Override
    protected void deleteData(int id) throws ValidationException {
        controller.delete(id);
    }
}
