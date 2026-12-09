package tourneyhub.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Fungsi bantu validasi dan format. */
public final class Validator {
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter PRETTY = DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID"));

    private Validator() { }

    public static String required(String value, String label) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(label + " wajib diisi.");
        }
        return value.trim();
    }

    /** Membatasi panjang teks agar sesuai kolom database dan tidak membanjiri aplikasi. */
    public static String limit(String value, String label, int max) throws ValidationException {
        if (value != null && value.length() > max) {
            throw new ValidationException(label + " maksimal " + max + " karakter.");
        }
        return value;
    }

    public static int positiveInt(String value, String label) throws ValidationException {
        String v = required(value, label);
        try {
            int n = Integer.parseInt(v);
            if (n <= 0) throw new ValidationException(label + " harus lebih dari 0.");
            return n;
        } catch (NumberFormatException ex) {
            throw new ValidationException(label + " harus berupa angka bulat.");
        }
    }

    public static long nonNegativeLong(String value, String label) throws ValidationException {
        String v = required(value, label).replace(".", "");
        try {
            long n = Long.parseLong(v);
            if (n < 0) throw new ValidationException(label + " tidak boleh negatif.");
            return n;
        } catch (NumberFormatException ex) {
            throw new ValidationException(label + " harus berupa angka.");
        }
    }

    public static LocalDate date(String value, String label) throws ValidationException {
        String v = required(value, label);
        try {
            return LocalDate.parse(v, DATE_FMT);
        } catch (DateTimeParseException ex) {
            throw new ValidationException(label + " harus berformat yyyy-MM-dd, contoh 2026-12-20.");
        }
    }

    public static String phone(String value, String label) throws ValidationException {
        String v = required(value, label);
        if (!v.matches("^[0-9+\\-\\s]{8,16}$")) {
            throw new ValidationException(label + " tidak valid (8-16 digit angka).");
        }
        return v;
    }

    public static String rupiah(long amount) {
        if (amount == 0) return "Gratis";
        NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));
        return "Rp " + nf.format(amount);
    }

    public static String pretty(LocalDate d) {
        return d == null ? "-" : PRETTY.format(d);
    }
}
