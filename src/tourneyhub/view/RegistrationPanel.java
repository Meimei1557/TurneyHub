package tourneyhub.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import tourneyhub.controller.RegistrationController;
import tourneyhub.controller.TeamController;
import tourneyhub.controller.TournamentController;
import tourneyhub.model.PaymentProof;
import tourneyhub.model.Registration;
import tourneyhub.model.Tournament;
import tourneyhub.util.ValidationException;
import tourneyhub.util.Validator;
import tourneyhub.view.ui.FlatButton;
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
    private final JTextField fCaptain = Ui.field();
    private final JTextField fOrigin = Ui.field();
    private final JTextField fContact = Ui.field();
    private final JTextField fMembers = Ui.field();
    private final boolean admin;
    private final JLabel feeInfo = Ui.label(" ", Theme.BOLD, Theme.ACCENT);
    private final JLabel proofName = Ui.label("Belum ada file dipilih", Theme.SMALL, Theme.MUTED);
    private File proofFile;

    public RegistrationPanel(RegistrationController controller,
                             TournamentController tournamentController,
                             TeamController teamController, boolean admin) {
        super("Pendaftaran", admin ? "Tim yang mengikuti turnamen tertentu beserta status pembayarannya. Data tim ada di menu Tim Peserta."
                        : "Daftarkan tim Anda, unggah foto bukti pembayaran, dan pantau statusnya.",
                new String[] { "ID", "Turnamen", "Tim", "Tanggal", "Pembayaran", "Bukti" });
        this.controller = controller;
        this.tournamentController = tournamentController;
        this.admin = admin;
        init();
        if (!admin) setDeleteText("Batalkan");
    }

    @Override
    protected void buildForm() {
        for (String s : Registration.STATUSES) fStatus.addItem(s);
        fTeam.setFont(Theme.BOLD); fTeam.setForeground(Theme.TEXT); fTeam.setBackground(Theme.CARD);
        fTournament.setFont(Theme.BOLD); fTournament.setForeground(Theme.TEXT); fTournament.setBackground(Theme.CARD);
        setFormHint("Satu tim hanya boleh daftar sekali per turnamen");
        addField("Turnamen", fTournament);
        if (!admin) {
            setFormHint("Isi data, pilih foto bukti (opsional), lalu Simpan");
            addField("Biaya & rekening", feeInfo);
            fTournament.addActionListener(e -> updateFeeInfo());
        }
        fTeam.setToolTipText("Ketik nama tim secara manual");
        addField("Nama Tim", fTeam);
        if (!admin) {
            addField("Nama kapten", fCaptain);
            addField("Kontak WhatsApp (08.. / 62..)", fContact);
            addField("Asal tim / instansi", fOrigin);
            addField("Jumlah pemain (maks. 10)", fMembers);
        }
        if (admin) addField("Status pembayaran", fStatus);
        addField("Catatan (opsional)", fNotes);

        JPanel proofRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        proofRow.setOpaque(false);
        if (!admin) {
            FlatButton pick = new FlatButton("Pilih Foto", FlatButton.Kind.GHOST);
            pick.addActionListener(e -> {
                File f = chooseProof((java.awt.Component) e.getSource());
                if (f != null) { proofFile = f; proofName.setText(f.getName() + " (" + f.length() / 1024 + " KB)"); }
            });
            proofRow.add(pick);
        }
        FlatButton view = new FlatButton("Lihat Bukti", FlatButton.Kind.GHOST);
        view.addActionListener(e -> viewProof((java.awt.Component) e.getSource()));
        proofRow.add(view);
        addField("Bukti pembayaran", proofRow);
        if (!admin) {
            proofName.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);
            addField("File dipilih", proofName);
        }
    }

    private void updateFeeInfo() {
        Tournament t = (Tournament) fTournament.getSelectedItem();
        feeInfo.setText(t == null ? " " : Validator.rupiah(t.getFee()));
        feeInfo.setToolTipText(RegistrationController.PAYMENT_INFO);
        if (t != null && t.getFee() > 0) setFormHint(RegistrationController.PAYMENT_INFO);
    }

    private File chooseProof(java.awt.Component from) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih foto bukti pembayaran (JPG / PNG / PDF; foto besar otomatis dikecilkan)");
        chooser.setFileFilter(new FileNameExtensionFilter("Gambar / PDF (jpg, png, pdf)", "jpg", "jpeg", "png", "pdf"));
        return chooser.showOpenDialog(from) == JFileChooser.APPROVE_OPTION ? chooser.getSelectedFile() : null;
    }

    /** Menampilkan bukti: gambar tampil di dialog, PDF dibuka dengan aplikasi bawaan. */
    private void viewProof(java.awt.Component from) {
        if (selectedId == null) { Ui.error(this, "Pilih satu pendaftaran di tabel terlebih dahulu."); return; }
        try {
            PaymentProof p = controller.proof(selectedId);
            if (!p.isImage()) {
                File tmp = File.createTempFile("bukti", ".pdf");
                tmp.deleteOnExit();                       // dihapus saat aplikasi ditutup
                tmp.setReadable(false, false);
                tmp.setReadable(true, true);              // hanya pemilik komputer yang boleh membaca
                java.nio.file.Files.write(tmp.toPath(), p.getData());
                java.awt.Desktop.getDesktop().open(tmp);
                return;
            }
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(p.getData()));
            if (img == null) { Ui.error(this, "Gambar bukti tidak dapat dibaca."); return; }
            final JLabel pic = new JLabel();
            pic.setHorizontalAlignment(JLabel.CENTER);
            final java.awt.Dimension view = new java.awt.Dimension(
                    Math.min(960, java.awt.Toolkit.getDefaultToolkit().getScreenSize().width - 160),
                    Math.min(560, java.awt.Toolkit.getDefaultToolkit().getScreenSize().height - 300));
            final Runnable[] fit = new Runnable[1];
            fit[0] = new Runnable() { @Override public void run() {
                double sc = Math.min(1.0, Math.min((view.width - 24.0) / img.getWidth(), (view.height - 24.0) / img.getHeight()));
                pic.setIcon(new ImageIcon(img.getScaledInstance(Math.max(1, (int) (img.getWidth() * sc)),
                        Math.max(1, (int) (img.getHeight() * sc)), Image.SCALE_SMOOTH)));
            } };
            fit[0].run();
            JScrollPane sp = Ui.scrollInner(pic);
            sp.setPreferredSize(view);
            FlatButton fitBtn = new FlatButton("Pas Layar", FlatButton.Kind.GHOST);
            FlatButton fullBtn = new FlatButton("Ukuran Asli (geser untuk membaca)", FlatButton.Kind.GHOST);
            fitBtn.addActionListener(e -> fit[0].run());
            fullBtn.addActionListener(e -> pic.setIcon(new ImageIcon(img)));
            JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            tools.setOpaque(false);
            tools.add(fitBtn);
            tools.add(fullBtn);
            JPanel box = new JPanel(new BorderLayout(0, 10));
            box.setOpaque(false);
            box.add(tools, BorderLayout.NORTH);
            box.add(sp, BorderLayout.CENTER);
            box.add(Ui.label("Diunggah oleh " + p.getUploadedBy() + "  |  " + p.getFileName(), Theme.SMALL, Theme.MUTED),
                    BorderLayout.SOUTH);
            tourneyhub.view.ui.Dialogs.ask(from, "Bukti Pembayaran #" + selectedId, box, "Tutup", null, false);
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
        } catch (IOException ex) {
            Ui.error(this, "Bukti tidak dapat dibuka: " + ex.getMessage());
        }
    }

    @Override
    protected void configureTable() {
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
        Set<Integer> withProof = controller.idsWithProof();
        for (Registration r : controller.search(keyword)) {
            model.addRow(new Object[] {
                r.getId(), controller.tournamentName(r.getTournamentId()),
                controller.teamName(r), Validator.pretty(r.getRegisteredAt()),
                r.getPaymentStatus(), withProof.contains(r.getId()) ? "Ada" : "-"
            });
        }
    }

    @Override
    protected void fillForm(int id) {
        Registration r = controller.findAny(id);
        if (r == null) return;
        selectTournament(r.getTournamentId());
        fTeam.setText(controller.teamName(r));
        fStatus.setSelectedItem(r.getPaymentStatus());
        fNotes.setText(r.getNotes());
        if (!admin) {
            tourneyhub.model.Team tm = controller.teamOf(r);
            fCaptain.setText(tm == null ? "" : tm.getCaptain());
            fContact.setText(tm == null ? "" : tm.getContact());
            fOrigin.setText(tm == null ? "" : tm.getCampus());
            fMembers.setText(tm == null ? "" : String.valueOf(tm.getMembers()));
        }
    }

    @Override
    protected void clearFields() {
        if (fTournament.getItemCount() > 0) fTournament.setSelectedIndex(0);
        fTeam.setText("");
        fStatus.setSelectedIndex(0);
        fNotes.setText("");
        fCaptain.setText("");
        fContact.setText("");
        fOrigin.setText("");
        fMembers.setText("");
        proofFile = null;
        proofName.setText("Belum ada file dipilih");
        updateFeeInfo();
    }

    @Override
    protected void save(Integer id) throws ValidationException {
        Tournament t = (Tournament) fTournament.getSelectedItem();
        String team = fTeam.getText().trim();
        String status = (String) fStatus.getSelectedItem();
        if (!admin) {
            if (id == null) {
                controller.createByUser(t, team, fCaptain.getText(), fContact.getText(), fOrigin.getText(),
                        fMembers.getText(), fNotes.getText(), proofFile);
            } else if (proofFile != null) {
                controller.uploadProof(id, proofFile);
            } else {
                throw new ValidationException("Untuk mengunggah ulang bukti, pilih foto lalu klik Perbarui.\n"
                        + "Untuk pendaftaran baru, gunakan tombol Tambah.");
            }
            return;
        }
        if (id == null) {
            controller.create(t, team, status, fNotes.getText());
        } else {
            controller.update(id, t, team, status, fNotes.getText());
        }
    }

    @Override
    protected void deleteData(int id) throws ValidationException {
        if (admin) controller.delete(id); else controller.cancel(id);
    }

    private void selectTournament(int id) {
        for (int i = 0; i < fTournament.getItemCount(); i++) {
            if (fTournament.getItemAt(i).getId() == id) { fTournament.setSelectedIndex(i); return; }
        }
    }

}
