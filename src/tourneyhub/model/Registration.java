package tourneyhub.model;

import java.time.LocalDate;

/** Entitas 3: Pendaftaran (relasi Tim - Turnamen). */
public class Registration {
    public static final String BELUM_BAYAR = "Belum Bayar";
    public static final String LUNAS = "Lunas";
    public static final String DIBATALKAN = "Dibatalkan";
    public static final String[] STATUSES = { BELUM_BAYAR, LUNAS, DIBATALKAN };

    private int id;
    private int tournamentId;
    private int teamId;
    private LocalDate registeredAt;
    private String paymentStatus;
    private String notes;

    public Registration() { }

    public Registration(int id, int tournamentId, int teamId, LocalDate registeredAt,
                        String paymentStatus, String notes) {
        this.id = id;
        this.tournamentId = tournamentId;
        this.teamId = teamId;
        this.registeredAt = registeredAt;
        this.paymentStatus = paymentStatus;
        this.notes = notes;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    public LocalDate getRegisteredAt() { return registeredAt; }
    public void setRegisteredAt(LocalDate registeredAt) { this.registeredAt = registeredAt; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
