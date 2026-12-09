package tourneyhub;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import tourneyhub.controller.AppContext;
import tourneyhub.db.DataAccessException;
import tourneyhub.db.Database;
import tourneyhub.util.SeedData;
import tourneyhub.view.LoginFrame;
import tourneyhub.view.MainFrame;
import tourneyhub.view.ui.Theme;

/** Titik masuk aplikasi TourneyHub: sambung database, tampilkan login, lalu jendela utama. */
public class Main {
    private static AppContext ctx;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Theme.install();
                Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
                    @Override public void uncaughtException(Thread t, final Throwable ex) {
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override public void run() {
                                ex.printStackTrace();   // detail teknis hanya ke konsol, tidak ke layar pengguna
                                tourneyhub.view.ui.Ui.error(null, "Terjadi kesalahan tak terduga.\n"
                                        + "Pastikan MySQL di XAMPP masih menyala, lalu coba lagi.");
                            }
                        });
                    }
                });
                try {
                    Database.initialize();
                    ctx = new AppContext();
                    SeedData.seedIfEmpty(ctx);
                } catch (DataAccessException ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage(), "TourneyHub - Database",
                            JOptionPane.ERROR_MESSAGE);
                    System.exit(1);
                    return;
                }
                showLogin();
            }
        });
    }

    /** Menampilkan layar login; setelah berhasil membuka jendela utama sesuai peran. */
    public static void showLogin() {
        ctx.auth.logout();
        new LoginFrame(ctx, new Runnable() {
            @Override public void run() { new MainFrame(ctx, new Runnable() {
                @Override public void run() { showLogin(); }
            }).setVisible(true); }
        }).setVisible(true);
    }
}
