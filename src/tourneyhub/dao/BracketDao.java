package tourneyhub.dao;
import tourneyhub.model.BracketMatch;
public class BracketDao extends CsvDao<BracketMatch> {
    public BracketDao(){ super("brackets.csv"); }
    protected BracketMatch fromRow(String[] c){
        if(c.length>=10) return new BracketMatch(Integer.parseInt(c[0]),Integer.parseInt(c[1]),c[2],c[8],c[9],Integer.parseInt(c[5]),Integer.parseInt(c[6]),Boolean.parseBoolean(c[7]));
        // Format CSV lama (8 kolom): identitas tim berbasis ID tetap dibaca.
        return new BracketMatch(Integer.parseInt(c[0]),Integer.parseInt(c[1]),c[2],Integer.parseInt(c[3]),Integer.parseInt(c[4]),Integer.parseInt(c[5]),Integer.parseInt(c[6]),Boolean.parseBoolean(c[7]));
    }
    protected String[] toRow(BracketMatch m){return new String[]{""+m.getId(),""+m.getTournamentId(),m.getRound(),""+m.getTeamAId(),""+m.getTeamBId(),""+m.getScoreA(),""+m.getScoreB(),""+m.isPlayed(),m.getTeamAName(),m.getTeamBName()};}
    protected int getId(BracketMatch m){return m.getId();} protected void setId(BracketMatch m,int id){m.setId(id);}
}
