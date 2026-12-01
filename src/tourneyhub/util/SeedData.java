package tourneyhub.util;

import java.time.LocalDate;
import tourneyhub.controller.RegistrationController;
import tourneyhub.controller.TeamController;
import tourneyhub.controller.TournamentController;
import tourneyhub.model.Registration;

/** Mengisi data contoh saat aplikasi pertama kali dijalankan (data kosong). */
public final class SeedData {
    private SeedData() { }

    public static void seedIfEmpty(TournamentController tc, TeamController teamC, RegistrationController rc) {
        if (!tc.findAll().isEmpty() || !teamC.findAll().isEmpty()) return;
        try {
            LocalDate d = LocalDate.now();
            tc.create("TourneyHub Futsal Cup", "Futsal", d.plusDays(12).toString(), "GOR Futsal Utama", "8", "150000");
            tc.create("Liga Futsal Kampus", "Futsal", d.plusDays(25).toString(), "Lapangan Futsal Kampus", "16", "200000");
            tc.create("Piala Futsal Pemula", "Futsal", d.plusDays(40).toString(), "GOR Serbaguna", "24", "0");
            tc.create("Kejuaraan Futsal Terbuka", "Futsal", d.minusDays(60).toString(), "GOR Kota", "12", "100000");

            teamC.create("Garuda Futsal", "Raka Pratama", "081234567801", "Klub Futsal Nusantara", "5");
            teamC.create("Rajawali FC", "Dinda Salsabila", "081234567802", "Akademi Futsal Garuda", "5");
            teamC.create("Satria Muda FC", "Bima Saputra", "081234567803", "Komunitas Futsal Bahari", "6");
            teamC.create("Bintang Timur FC", "Nadia Putri", "081234567804", "Klub Futsal Nusantara", "5");
            teamC.create("Putra Arena FC", "Fajar Nugroho", "081234567805", "Klub Futsal Cendekia", "4");

            rc.create(tc.find(1), teamC.find(1), Registration.LUNAS, "Slot prioritas");
            rc.create(tc.find(1), teamC.find(2), Registration.LUNAS, "");
            rc.create(tc.find(1), teamC.find(3), Registration.BELUM_BAYAR, "Janji transfer besok");
            rc.create(tc.find(2), teamC.find(4), Registration.LUNAS, "");
            rc.create(tc.find(2), teamC.find(5), Registration.BELUM_BAYAR, "");
            rc.create(tc.find(3), teamC.find(2), Registration.LUNAS, "Gratis");
            rc.create(tc.find(1), teamC.find(5), Registration.DIBATALKAN, "Mengundurkan diri");
        } catch (ValidationException ex) {
            System.err.println("Gagal mengisi data contoh: " + ex.getMessage());
        }
    }
}
