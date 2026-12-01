package tourneyhub.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import tourneyhub.util.ValidationException;
import tourneyhub.view.ui.FlatButton;
import tourneyhub.view.ui.RoundedPanel;
import tourneyhub.view.ui.Theme;
import tourneyhub.view.ui.Ui;

/**
 * Kerangka halaman CRUD (tabel di kiri, form di kanan).
 * Subclass cukup mengisi form, memuat baris tabel, dan memanggil controller.
 */
public abstract class BaseCrudPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JTextField search = Ui.field();
    protected Integer selectedId = null;

    private final JPanel formBody = new JPanel();
    private final JLabel formTitle = Ui.label("Tambah Data", Theme.H2, Theme.TEXT);
    private final JLabel formHint = Ui.label(" ", Theme.SMALL, Theme.MUTED);
    private final JLabel countLabel = Ui.label("0 data", Theme.BASE, Theme.MUTED);
    private final JLabel flash = Ui.label(" ", Theme.BOLD, Theme.OK);
    private final FlatButton btnSave = new FlatButton("Simpan", FlatButton.Kind.PRIMARY);
    private final FlatButton btnDelete = new FlatButton("Hapus", FlatButton.Kind.DANGER);
    private final FlatButton btnReset = new FlatButton("Bersihkan Form", FlatButton.Kind.GHOST);
    private Timer flashTimer;

    protected BaseCrudPanel(String title, String subtitle, String[] columns) {
        super(new BorderLayout(0, 20));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        model = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        Ui.styleTable(table);

        add(buildHeader(title, subtitle), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    // ------------------------------------------------------------ hook untuk subclass
    protected abstract void buildForm();
    protected abstract void loadRows(String keyword);
    protected abstract void fillForm(int id);
    protected abstract void clearFields();
    protected abstract void save(Integer id) throws ValidationException;
    protected abstract void deleteData(int id) throws ValidationException;
    protected void configureTable() { }
    protected void onRefresh() { }

    /** Wajib dipanggil di akhir konstruktor subclass. */
    protected final void init() {
        buildForm();
        configureTable();
        wireEvents();
        refresh();
    }

    /** Muat ulang data (dipanggil saat halaman dibuka). */
    public final void refresh() {
        onRefresh();
        reloadTable();
    }

    /** Muat ulang isi tabel saja (dipakai saat mengetik di kotak pencarian). */
    private void reloadTable() {
        loadRows(search.getText());
        countLabel.setText(model.getRowCount() + " data");
    }

    // ------------------------------------------------------------ util untuk subclass
    protected final void addField(String label, JComponent comp) {
        JLabel l = Ui.label(label.toUpperCase(), Theme.SMALL.deriveFont(java.awt.Font.BOLD), Theme.MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 2, 5, 0));
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        formBody.add(l);
        formBody.add(comp);
        formBody.add(javax.swing.Box.createVerticalStrut(12));
    }

    protected final void setFormHint(String text) { formHint.setText(text); }

    protected final void flash(String msg, Color color) {
        flash.setForeground(color);
        flash.setText(msg);
        if (flashTimer != null) flashTimer.stop();
        flashTimer = new Timer(3000, e -> flash.setText(" "));
        flashTimer.setRepeats(false);
        flashTimer.start();
    }

    protected final void resetForm() {
        selectedId = null;
        table.clearSelection();
        clearFields();
        formTitle.setText("Tambah Data");
        btnSave.setText("Simpan");
        btnDelete.setEnabled(false);
    }

    // ------------------------------------------------------------ susunan layar
    private JComponent buildHeader(String title, String subtitle) {
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(Ui.label(title, Theme.H1, Theme.TEXT));
        left.add(javax.swing.Box.createVerticalStrut(4));
        left.add(Ui.label(subtitle, Theme.BASE, Theme.MUTED));
        head.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        right.setOpaque(false);
        right.add(Ui.label("PENCARIAN", Theme.SMALL.deriveFont(java.awt.Font.BOLD), Theme.ACCENT));
        search.setPreferredSize(new Dimension(260, 38));
        right.add(search);
        head.add(right, BorderLayout.EAST);
        return head;
    }

    private JComponent buildBody() {
        JPanel body = new JPanel(new BorderLayout(20, 0));
        body.setOpaque(false);

        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), 22, Theme.CARD);
        tableCard.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));
        top.add(Ui.label("Daftar Data", Theme.H2, Theme.TEXT), BorderLayout.WEST);
        top.add(countLabel, BorderLayout.EAST);
        tableCard.add(top, BorderLayout.NORTH);
        tableCard.add(Ui.scroll(table), BorderLayout.CENTER);
        body.add(tableCard, BorderLayout.CENTER);

        RoundedPanel formCard = new RoundedPanel(new BorderLayout(), 22, Theme.CARD);
        formCard.setPreferredSize(new Dimension(330, 100));
        formCard.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel formTop = new JPanel();
        formTop.setOpaque(false);
        formTop.setLayout(new BoxLayout(formTop, BoxLayout.Y_AXIS));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        formTop.add(formTitle);
        formTop.add(javax.swing.Box.createVerticalStrut(2));
        formTop.add(formHint);
        formTop.add(javax.swing.Box.createVerticalStrut(16));
        formCard.add(formTop, BorderLayout.NORTH);

        formBody.setOpaque(false);
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));
        formCard.add(formBody, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        JPanel flashRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        flashRow.setOpaque(false);
        flashRow.add(flash);
        JPanel buttons = new JPanel(new GridLayout(1, 3, 8, 0));
        buttons.setOpaque(false);
        buttons.add(btnSave);
        buttons.add(btnDelete);
        buttons.add(btnReset);
        bottom.add(flashRow, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);
        formCard.add(bottom, BorderLayout.SOUTH);
        btnDelete.setEnabled(false);

        body.add(formCard, BorderLayout.EAST);
        return body;
    }

    // ------------------------------------------------------------ event
    private void wireEvents() {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row < 0) return;
            int id = Integer.parseInt(String.valueOf(model.getValueAt(row, 0)));
            selectedId = id;
            fillForm(id);
            formTitle.setText("Ubah Data #" + id);
            btnSave.setText("Perbarui");
            btnDelete.setEnabled(true);
        });

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void removeUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void changedUpdate(DocumentEvent e) { reloadTable(); }
        });

        btnSave.addActionListener(e -> {
            boolean editing = selectedId != null;
            try {
                save(selectedId);
                resetForm();
                refresh();
                flash(editing ? "Perubahan berhasil disimpan." : "Data berhasil ditambahkan.", Theme.OK);
            } catch (ValidationException ex) {
                Ui.error(this, ex.getMessage());
            }
        });

        btnDelete.addActionListener(e -> {
            if (selectedId == null) return;
            if (!Ui.confirm(this, "Hapus data #" + selectedId + "? Tindakan ini tidak bisa dibatalkan.")) return;
            try {
                deleteData(selectedId);
                resetForm();
                refresh();
                flash("Data berhasil dihapus.", Theme.WARN);
            } catch (ValidationException ex) {
                Ui.error(this, ex.getMessage());
            }
        });

        btnReset.addActionListener(e -> resetForm());
    }
}
