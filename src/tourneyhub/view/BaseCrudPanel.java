package tourneyhub.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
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
 * Kerangka halaman CRUD: tabel dengan kolom Aksi (Lihat, Edit, Hapus di tiap baris) + tombol Tambah; form muncul sebagai pop-up berlatar blur.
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
    private final FlatButton btnAdd = new FlatButton("Tambah", FlatButton.Kind.PRIMARY);
    private String deleteText = "Hapus";
    private boolean canEdit = true;
    private boolean canDelete = true;
    private Timer flashTimer;
    private String viewTitle = "Detail Data";

    protected BaseCrudPanel(String title, String subtitle, String[] columns) {
        super(new BorderLayout(0, 20));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 2, 2, 2));

        String[] cols = java.util.Arrays.copyOf(columns, columns.length + 1);
        cols[columns.length] = "Aksi";
        model = new DefaultTableModel(cols, 0) {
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
        JLabel l = Ui.label(label.toUpperCase(), Theme.SMALL_BOLD, Theme.TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(BorderFactory.createEmptyBorder(0, 2, 5, 0));
        comp.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (comp instanceof javax.swing.JScrollPane) comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, comp.getPreferredSize().height));
        else comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        formBody.add(l);
        formBody.add(comp);
        formBody.add(javax.swing.Box.createVerticalStrut(12));
    }

    protected final void setFormHint(String text) { formHint.setText(text); }

    /** Mode hanya-lihat (untuk User): hanya tombol Lihat yang tersedia. */
    protected final void setReadOnly() {
        btnAdd.setVisible(false);
        canEdit = false;
        canDelete = false;
        table.repaint();
    }

    /** Hanya tombol Lihat (pop-up detail) dengan judul khusus. */
    protected final void setDetailOnly(String title) {
        viewTitle = title;
        setReadOnly();
    }

    /** Mengganti teks tombol Hapus (mis. "Batalkan" untuk User). */
    protected final void setDeleteText(String text) { deleteText = text; table.repaint(); }

    /** Menyembunyikan tombol Simpan bila formulir hanya dipakai untuk melihat detail. */
    protected final void setSaveText(String text) { defaultSaveText = text; }
    private String defaultSaveText = "Save";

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
        right.add(Ui.label("CARI DATA", Theme.SMALL_BOLD, Theme.TEXT));
        search.setPreferredSize(new Dimension(260, 42));
        right.add(search);
        head.add(right, BorderLayout.EAST);
        return head;
    }

    private JComponent buildBody() {
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(), 32, Theme.CARD).clipChildren(true);
        tableCard.setBorder(BorderFactory.createEmptyBorder(3, 3, 3, 3));
        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(BorderFactory.createEmptyBorder(16, 22, 12, 22));
        JPanel row1 = new JPanel(new BorderLayout());
        row1.setOpaque(false);
        JPanel titleBox = new JPanel(new java.awt.GridBagLayout());
        titleBox.setOpaque(false);
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.insets = new java.awt.Insets(0, 0, 0, 14);
        titleBox.add(Ui.label("Daftar Data", Theme.H2, Theme.TEXT), gc);
        titleBox.add(flash, gc);
        row1.add(titleBox, BorderLayout.WEST);
        JPanel rightBox = new JPanel(new java.awt.GridBagLayout());
        rightBox.setOpaque(false);
        java.awt.GridBagConstraints gr = new java.awt.GridBagConstraints();
        gr.insets = new java.awt.Insets(0, 14, 0, 0);
        rightBox.add(countLabel, gr);
        rightBox.add(btnAdd, gr);
        row1.add(rightBox, BorderLayout.EAST);
        top.add(row1);
        tableCard.add(top, BorderLayout.NORTH);
        tableCard.add(Ui.scroll(table), BorderLayout.CENTER);

        formBody.setOpaque(false);
        formBody.setLayout(new BoxLayout(formBody, BoxLayout.Y_AXIS));
        return tableCard;
    }

    /** Isi pop-up: petunjuk + semua kolom isian dalam lebar tetap. */
    private JComponent formContent() {
        JPanel wrap = new JPanel(new BorderLayout(0, 12)) {
            private static final long serialVersionUID = 1L;
            @Override public Dimension getPreferredSize() {
                return new Dimension(440, super.getPreferredSize().height);
            }
        };
        wrap.setOpaque(false);
        wrap.add(formHint, BorderLayout.NORTH);
        wrap.add(formBody, BorderLayout.CENTER);
        return wrap;
    }

    /** Mengunci / membuka semua kolom isian (untuk mode Lihat). Tombol tidak ikut dikunci. */
    private static void lock(Component c, boolean locked, java.util.List<Component> changed) {
        if (c instanceof javax.swing.text.JTextComponent) {
            javax.swing.text.JTextComponent t = (javax.swing.text.JTextComponent) c;
            if (t.isEditable() == locked) { t.setEditable(!locked); changed.add(c); }
        } else if (c instanceof javax.swing.JComboBox || c instanceof javax.swing.JSpinner
                || c instanceof javax.swing.JCheckBox) {
            if (c.isEnabled() == locked) { c.setEnabled(!locked); changed.add(c); }
        }
        if (c instanceof java.awt.Container) for (Component k : ((java.awt.Container) c).getComponents()) lock(k, locked, changed);
    }

    private void openForm(final Integer id) {
        final boolean editing = id != null;
        if (editing) { selectedId = id; fillForm(id); }
        final java.util.function.Supplier<String> check = () -> {
            try {
                save(editing ? id : null);
                return null;
            } catch (ValidationException ex) {
                return ex.getMessage();
            }
        };
        formHint.setVisible(formHint.getText() != null && !formHint.getText().trim().isEmpty());
        boolean ok = tourneyhub.view.ui.Dialogs.ask(this, editing ? "Ubah Data #" + id : "Tambah Data",
                formContent(), editing ? "Perbarui" : defaultSaveText, "Batal", false, check);
        if (ok) {
            resetForm();
            refresh();
            flash(editing ? "Perubahan berhasil disimpan." : "Data berhasil ditambahkan.", Theme.OK);
        } else if (!editing) {
            resetForm();
        }
    }

    private void openView() {
        if (selectedId == null) { Ui.error(this, "Pilih satu baris di tabel terlebih dahulu."); return; }
        fillForm(selectedId);
        java.util.List<Component> changed = new java.util.ArrayList<Component>();
        lock(formBody, true, changed);
        formHint.setVisible(false);
        try {
            tourneyhub.view.ui.Dialogs.ask(this, viewTitle + " #" + selectedId, formContent(), "Tutup", null, false);
        } finally {
            for (Component k : changed) {
                if (k instanceof javax.swing.text.JTextComponent) ((javax.swing.text.JTextComponent) k).setEditable(true);
                else k.setEnabled(true);
            }
        }
    }

    // ------------------------------------------------------------ event
    // ------------------------------------------------------------ kolom Aksi (tombol di tiap baris)
    private static final int BTN_W = 64, BTN_H = 30;

    /** Tiga tombol sama bentuk dan sejajar: Lihat | Edit | Hapus (tampil per baris tabel). */
    private final class ActionCell extends JPanel implements javax.swing.table.TableCellRenderer {
        private static final long serialVersionUID = 1L;
        final FlatButton view = fixed("Lihat", FlatButton.Kind.GHOST);
        final FlatButton edit = fixed("Edit", FlatButton.Kind.PRIMARY);
        final FlatButton del = fixed(deleteText, FlatButton.Kind.DANGER);

        private FlatButton fixed(String text, FlatButton.Kind kind) {
            return new FlatButton(text, kind) {
                private static final long serialVersionUID = 1L;
                @Override public Dimension getPreferredSize() {
                    return new Dimension(deleteText.length() > 6 ? 82 : BTN_W, BTN_H);   // ketiga tombol selalu sama lebar
                }
            };
        }

        ActionCell() {
            super(new FlowLayout(FlowLayout.LEFT, 5, 0));
            for (FlatButton b : new FlatButton[] { view, edit, del }) {
                add(b);
            }
        }

        @Override public Dimension getPreferredSize() {
            int w = view.getPreferredSize().width;
            int n = 1;
            if (edit.isVisible()) { w += 5 + edit.getPreferredSize().width; n++; }
            if (del.isVisible()) { w += 5 + del.getPreferredSize().width; n++; }
            return new Dimension(w + 12 + 10, BTN_H + 14);
        }

        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            Component d = t.getDefaultRenderer(Object.class).getTableCellRendererComponent(t, "", sel, false, row, col);
            setOpaque(true);
            setBackground(d.getBackground());
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.GRID), BorderFactory.createEmptyBorder(7, 12, 7, 0)));
            edit.setVisible(canEdit);
            del.setVisible(canDelete);
            del.setText(deleteText);
            return this;
        }
    }

    private void handleActionClick(java.awt.event.MouseEvent e) {
        int row = table.rowAtPoint(e.getPoint());
        int col = table.columnAtPoint(e.getPoint());
        if (row < 0 || col != table.getColumnCount() - 1) return;
        table.setRowSelectionInterval(row, row);
        java.awt.Rectangle r = table.getCellRect(row, col, false);
        ActionCell cell = (ActionCell) table.prepareRenderer(table.getCellRenderer(row, col), row, col);
        cell.setBounds(0, 0, r.width, r.height);
        cell.doLayout();
        Component hit = cell.getComponentAt(e.getX() - r.x, e.getY() - r.y);
        if (hit == cell.view) openView();
        else if (hit == cell.edit && canEdit) openForm(selectedId);
        else if (hit == cell.del && canDelete) doDelete();
    }

    private void doDelete() {
        if (selectedId == null) return;
        if (!Ui.confirm(this, deleteText + " data #" + selectedId + "? Tindakan ini tidak bisa dibatalkan.")) return;
        try {
            deleteData(selectedId);
            resetForm();
            refresh();
            flash("Berhasil: " + deleteText.toLowerCase() + " data.", Theme.WARN);
        } catch (ValidationException ex) {
            Ui.error(this, ex.getMessage());
        }
    }

    private void wireEvents() {
        table.getColumnModel().getColumn(table.getColumnCount() - 1).setCellRenderer(new ActionCell());
        table.putClientProperty("keepLastColumn", Boolean.TRUE);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int row = table.getSelectedRow();
            if (row < 0) { selectedId = null; return; }
            selectedId = Integer.parseInt(String.valueOf(model.getValueAt(row, 0)));
        });
        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                handleActionClick(e);
                int col = table.columnAtPoint(e.getPoint());
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0 && col != table.getColumnCount() - 1) openView();
            }
        });
        table.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                boolean onAction = table.columnAtPoint(e.getPoint()) == table.getColumnCount() - 1 && table.rowAtPoint(e.getPoint()) >= 0;
                table.setCursor(onAction ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR) : java.awt.Cursor.getDefaultCursor());
            }
        });

        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void removeUpdate(DocumentEvent e) { reloadTable(); }
            @Override public void changedUpdate(DocumentEvent e) { reloadTable(); }
        });

        btnAdd.addActionListener(e -> { resetForm(); openForm(null); });
    }
}
