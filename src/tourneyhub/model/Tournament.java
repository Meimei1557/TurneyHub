package tourneyhub.model;

import java.time.LocalDate;

/** Entitas 1: Turnamen. */
public class Tournament {
    private int id;
    private String name;
    private String game;
    private LocalDate date;
    private String location;
    private int quota;
    private long fee;

    public Tournament() { }

    public Tournament(int id, String name, String game, LocalDate date,
                      String location, int quota, long fee) {
        this.id = id;
        this.name = name;
        this.game = game;
        this.date = date;
        this.location = location;
        this.quota = quota;
        this.fee = fee;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGame() { return game; }
    public void setGame(String game) { this.game = game; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public int getQuota() { return quota; }
    public void setQuota(int quota) { this.quota = quota; }
    public long getFee() { return fee; }
    public void setFee(long fee) { this.fee = fee; }

    @Override
    public String toString() { return name; }
}
