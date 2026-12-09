package tourneyhub.model;

/** Data satu pertandingan pada bagan turnamen. */
public class BracketMatch {
    private int id, tournamentId, teamAId, teamBId, scoreA, scoreB;
    private String round, teamAName, teamBName;
    private boolean played;
    private String status = "Belum Main";
    private String kickoff = "";
    public static final String BELUM = "Belum Main", LIVE = "Berlangsung", SELESAI = "Selesai";
    public static final String[] STATUSES = { BELUM, LIVE, SELESAI };
    public String getStatus(){return played ? SELESAI : status;} public void setStatus(String v){status=v==null||v.isEmpty()?BELUM:v;}
    public String getKickoff(){return kickoff;} public void setKickoff(String v){kickoff=v==null?"":v;}
    public BracketMatch() {}
    public BracketMatch(int id, int tournamentId, String round, int teamAId, int teamBId, int scoreA, int scoreB, boolean played) {
        this.id=id; this.tournamentId=tournamentId; this.round=round; this.teamAId=teamAId; this.teamBId=teamBId; this.teamAName=""; this.teamBName=""; this.scoreA=scoreA; this.scoreB=scoreB; this.played=played;
    }
    public BracketMatch(int id, int tournamentId, String round, String teamAName, String teamBName, int scoreA, int scoreB, boolean played) {
        this(id,tournamentId,round,0,0,scoreA,scoreB,played); this.teamAName=teamAName; this.teamBName=teamBName;
    }
    public String getTeamAName(){return teamAName;} public void setTeamAName(String v){teamAName=v==null?"":v;}
    public String getTeamBName(){return teamBName;} public void setTeamBName(String v){teamBName=v==null?"":v;}
    public int getId(){return id;} public void setId(int v){id=v;}
    public int getTournamentId(){return tournamentId;} public void setTournamentId(int v){tournamentId=v;}
    public String getRound(){return round;} public void setRound(String v){round=v;}
    public int getTeamAId(){return teamAId;} public void setTeamAId(int v){teamAId=v;}
    public int getTeamBId(){return teamBId;} public void setTeamBId(int v){teamBId=v;}
    public int getScoreA(){return scoreA;} public void setScoreA(int v){scoreA=v;}
    public int getScoreB(){return scoreB;} public void setScoreB(int v){scoreB=v;}
    public boolean isPlayed(){return played;} public void setPlayed(boolean v){played=v;}
}
