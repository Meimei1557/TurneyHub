package tourneyhub.util;

/** Menerjemahkan error teknis database menjadi kalimat yang mudah dipahami pengguna. */
public final class ErrorText {
    private ErrorText() { }

    public static String of(Throwable e) {
        String m = e.getMessage() == null ? "" : e.getMessage();
        String low = m.toLowerCase();
        if (low.contains("foreign key") || low.contains("cannot delete or update a parent row")) {
            return "Data tidak bisa diproses karena masih berelasi dengan data lain.\n"
                    + "Hapus atau ubah data yang terkait terlebih dahulu.";
        }
        if (low.contains("duplicate entry")) {
            return "Data sudah ada (duplikat). Gunakan nilai yang berbeda.";
        }
        if (low.contains("communications link") || low.contains("connection refused")
                || low.contains("could not connect") || low.contains("unable to connect")) {
            return "Tidak dapat terhubung ke MySQL.\nPastikan server MySQL (XAMPP/Laragon) sudah dinyalakan.";
        }
        return "Terjadi kesalahan database:\n" + m;
    }
}
