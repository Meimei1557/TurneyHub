package tourneyhub.model;

/** Entitas 2: Tim peserta. */
public class Team {
    private int id;
    private String name;
    private String captain;
    private String contact;
    private String campus;
    private int members;

    public Team() { }

    public Team(int id, String name, String captain, String contact,
                String campus, int members) {
        this.id = id;
        this.name = name;
        this.captain = captain;
        this.contact = contact;
        this.campus = campus;
        this.members = members;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCaptain() { return captain; }
    public void setCaptain(String captain) { this.captain = captain; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public String getCampus() { return campus; }
    public void setCampus(String campus) { this.campus = campus; }
    public int getMembers() { return members; }
    public void setMembers(int members) { this.members = members; }

    @Override
    public String toString() { return name; }
}
