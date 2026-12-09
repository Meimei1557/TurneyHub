package tourneyhub.view.ui;

import java.util.List;
import java.util.function.ToIntFunction;
import javax.swing.JComboBox;

/** Bantuan mengisi combo box berisi entitas sambil mempertahankan pilihan berdasarkan id. */
public final class Combos {
    private Combos() { }

    @SuppressWarnings("unchecked")
    public static <T> void fill(JComboBox<T> box, List<T> items, ToIntFunction<T> idOf) {
        int keep = -1;
        Object sel = box.getSelectedItem();
        if (sel != null) keep = idOf.applyAsInt((T) sel);
        box.removeAllItems();
        for (T item : items) box.addItem(item);
        if (keep >= 0) select(box, keep, idOf);
    }

    public static <T> void select(JComboBox<T> box, int id, ToIntFunction<T> idOf) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (idOf.applyAsInt(box.getItemAt(i)) == id) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    public static void fillStrings(JComboBox<String> box, String[] values) {
        box.removeAllItems();
        for (String v : values) box.addItem(v);
    }
}
