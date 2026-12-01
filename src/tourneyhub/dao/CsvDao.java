package tourneyhub.dao;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import tourneyhub.util.CsvUtil;

/**
 * DAO generik berbasis file CSV (folder "data").
 * Setiap file CSV berperan sebagai satu tabel database.
 */
public abstract class CsvDao<T> {
    private final Path file;
    private final List<T> items = new ArrayList<T>();
    private int nextId = 1;
    private boolean loaded = false;

    protected CsvDao(String fileName) {
        this.file = Paths.get("data", fileName);
    }

    protected abstract T fromRow(String[] cols);
    protected abstract String[] toRow(T item);
    protected abstract int getId(T item);
    protected abstract void setId(T item, int id);

    private void ensureLoaded() {
        if (loaded) return;
        loaded = true;
        try {
            if (Files.exists(file)) {
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    if (line.trim().isEmpty()) continue;
                    try {
                        T item = fromRow(CsvUtil.decode(line));
                        items.add(item);
                        nextId = Math.max(nextId, getId(item) + 1);
                    } catch (RuntimeException ex) {
                        // baris rusak dilewati agar aplikasi tetap jalan
                    }
                }
            }
        } catch (IOException ex) {
            System.err.println("Gagal membaca " + file + ": " + ex.getMessage());
        }
    }

    private void persist() {
        try {
            Files.createDirectories(file.getParent());
            List<String> lines = new ArrayList<String>();
            for (T item : items) lines.add(CsvUtil.encode(toRow(item)));
            Files.write(file, lines, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Gagal menyimpan data: " + ex.getMessage(), ex);
        }
    }

    /** READ: semua data. */
    public List<T> findAll() {
        ensureLoaded();
        return new ArrayList<T>(items);
    }

    /** READ: satu data berdasarkan id (null jika tidak ada). */
    public T findById(int id) {
        ensureLoaded();
        for (T item : items) if (getId(item) == id) return item;
        return null;
    }

    /** CREATE. */
    public T insert(T item) {
        ensureLoaded();
        setId(item, nextId++);
        items.add(item);
        persist();
        return item;
    }

    /** UPDATE. */
    public boolean update(T item) {
        ensureLoaded();
        for (int i = 0; i < items.size(); i++) {
            if (getId(items.get(i)) == getId(item)) {
                items.set(i, item);
                persist();
                return true;
            }
        }
        return false;
    }

    /** DELETE. */
    public boolean delete(int id) {
        ensureLoaded();
        for (int i = 0; i < items.size(); i++) {
            if (getId(items.get(i)) == id) {
                items.remove(i);
                persist();
                return true;
            }
        }
        return false;
    }
}
