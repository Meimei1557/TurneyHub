package tourneyhub.model;

import java.time.LocalDateTime;

/** Jadwal dan hasil pertandingan antara dua tim dalam satu turnamen. */
public class Match {
    public static final String TERJADWAL = "Terjadwal";
    public static final String BERLANGSUNG = "Berlangsung";
    public static final String SELESAI = "Selesai";
    public static final String[] STATUSES = { TERJADWAL, BERLANGSUNG, SELESAI };

    private int id;
    private int tournamentId;
    private String roundName;
    private int teamAId;
    private int teamBId;
    private LocalDateTime time;
    private int scoreA;
    private int scoreB;
    private String status;

    public Match() { }

    public Match(int id, int tournamentId, String roundName, int teamAId, int teamBId,
                 LocalDateTime time, int scoreA, int scoreB, String status) {
        this.id = id;
        this.tournamentId = tournamentId;
        this.roundName = roundName;
        this.teamAId = teamAId;
        this.teamBId = teamBId;
        this.time = time;
        this.scoreA = scoreA;
        this.scoreB = scoreB;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }
    public String getRoundName() { return roundName; }
    public void setRoundName(String roundName) { this.roundName = roundName; }
    public int getTeamAId() { return teamAId; }
    public void setTeamAId(int teamAId) { this.teamAId = teamAId; }
    public int getTeamBId() { return teamBId; }
    public void setTeamBId(int teamBId) { this.teamBId = teamBId; }
    public LocalDateTime getTime() { return time; }
    public void setTime(LocalDateTime time) { this.time = time; }
    public int getScoreA() { return scoreA; }
    public void setScoreA(int scoreA) { this.scoreA = scoreA; }
    public int getScoreB() { return scoreB; }
    public void setScoreB(int scoreB) { this.scoreB = scoreB; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
