package tourneyhub.model;

/** Sponsor sebuah turnamen. */
public class Sponsor {
    public static final String[] TIERS = { "Platinum", "Gold", "Silver", "Bronze" };

    private int id;
    private int tournamentId;
    private String name;
    private String tier;
    private String contact;
    private long amount;

    public Sponsor() { }

    public Sponsor(int id, int tournamentId, String name, String tier, String contact, long amount) {
        this.id = id;
        this.tournamentId = tournamentId;
        this.name = name;
        this.tier = tier;
        this.contact = contact;
        this.amount = amount;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTournamentId() { return tournamentId; }
    public void setTournamentId(int tournamentId) { this.tournamentId = tournamentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTier() { return tier; }
    public void setTier(String tier) { this.tier = tier; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }

    @Override
    public String toString() { return name; }
}
