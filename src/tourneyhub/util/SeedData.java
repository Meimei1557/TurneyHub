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
            tc.create("Neon Cup Season 1", "Mobile Legends", d.plusDays(12).toString(), "Aula Utama Kampus", "8", "150000");
            tc.create("Campus Clutch Open", "Valorant", d.plusDays(25).toString(), "Lab Multimedia", "16", "200000");
            tc.create("Rookie Rumble", "Free Fire", d.plusDays(40).toString(), "Online (Discord)", "24", "0");
            tc.create("Legacy Cup 2025", "PUBG Mobile", d.minusDays(60).toString(), "Gedung Serbaguna", "12", "100000");

            teamC.create("Phoenix Rising", "Raka Pratama", "081234567801", "Universitas Nusantara", "5");
            teamC.create("Shadow Nexus", "Dinda Salsabila", "081234567802", "Politeknik Garuda", "5");
            teamC.create("Quantum Wolves", "Bima Saputra", "081234567803", "Institut Teknologi Bahari", "6");
            teamC.create("Pixel Pirates", "Nadia Putri", "081234567804", "Universitas Nusantara", "5");
            teamC.create("Crimson Echo", "Fajar Nugroho", "081234567805", "Universitas Cendekia", "4");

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
