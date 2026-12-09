package tourneyhub.model;

/** Pemain / anggota sebuah tim. */
public class Player {
    private int id;
    private int teamId;
    private String name;
    private String nickname;
    private String role;
    private String nim;

    public Player() { }

    public Player(int id, int teamId, String name, String nickname, String role, String nim) {
        this.id = id;
        this.teamId = teamId;
        this.name = name;
        this.nickname = nickname;
        this.role = role;
        this.nim = nim;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTeamId() { return teamId; }
    public void setTeamId(int teamId) { this.teamId = teamId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    @Override
    public String toString() { return name; }
}
