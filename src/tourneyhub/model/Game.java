package tourneyhub.model;

/** Cabang lomba / game yang dipertandingkan. */
public class Game {
    private int id;
    private String name;
    private String genre;
    private String platform;
    private int teamSize;

    public Game() { }

    public Game(int id, String name, String genre, String platform, int teamSize) {
        this.id = id;
        this.name = name;
        this.genre = genre;
        this.platform = platform;
        this.teamSize = teamSize;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }
    public int getTeamSize() { return teamSize; }
    public void setTeamSize(int teamSize) { this.teamSize = teamSize; }

    @Override
    public String toString() { return name; }
}
