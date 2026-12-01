package tourneyhub.view;

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.swing.*;
import tourneyhub.dao.BracketDao;
import tourneyhub.controller.*;
import tourneyhub.model.*;
import tourneyhub.view.ui.*;

/** Bagan pertandingan yang diisi dan disusun manual oleh pengelola turnamen. */
public class BracketPanel extends JPanel {
    private static final long serialVersionUID=1L;
    private final TournamentController tournaments; private final RegistrationController registrations; private final TeamController teams; private final BracketDao dao;
    private final JComboBox<Tournament> tournament=Ui.combo();
    private final BracketBoard board=new BracketBoard();
    public BracketPanel(TournamentController t, RegistrationController r, TeamController tm, BracketDao d){
        super(new BorderLayout(0,16)); tournaments=t; registrations=r; teams=tm; dao=d; setBackground(Theme.BG); setBorder(BorderFactory.createEmptyBorder(26,28,26,28));
        JLabel title=Ui.label("Bagan Pertandingan",Theme.H1,Theme.TEXT); JLabel sub=Ui.label("Susun pertandingan sendiri: pilih babak, tentukan kedua tim, lalu masukkan skor.",Theme.BASE,Theme.MUTED);
        JPanel heading=new JPanel(); heading.setOpaque(false); heading.setLayout(new BoxLayout(heading,BoxLayout.Y_AXIS)); heading.add(title); heading.add(Box.createVerticalStrut(7)); heading.add(sub);
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0)); controls.setOpaque(false); tournament.setPreferredSize(new Dimension(260,38)); controls.add(Ui.label("TURNAMEN",Theme.SMALL.deriveFont(Font.BOLD),Theme.TEXT)); controls.add(tournament);
        FlatButton addMatch=new FlatButton("Tambah Pertandingan",FlatButton.Kind.PRIMARY); FlatButton editMatch=new FlatButton("Atur Tim / Skor",FlatButton.Kind.GHOST); FlatButton removeMatch=new FlatButton("Hapus Pertandingan",FlatButton.Kind.GHOST); controls.add(addMatch); controls.add(editMatch); controls.add(removeMatch);
        JPanel top=new JPanel(new BorderLayout(0,13)); top.setOpaque(false); top.add(heading,BorderLayout.NORTH); top.add(controls,BorderLayout.SOUTH); add(top,BorderLayout.NORTH);
        board.setBackground(Theme.CARD); JScrollPane scroll=new JScrollPane(board); scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER)); scroll.getViewport().setBackground(Theme.CARD); add(scroll,BorderLayout.CENTER);
        addMatch.addActionListener(e->addManualMatch()); editMatch.addActionListener(e->editSelected()); removeMatch.addActionListener(e->deleteSelected()); tournament.addActionListener(e->loadBoard()); board.addMouseListener(new MouseAdapter(){public void mouseClicked(MouseEvent e){int id=board.matchAt(e.getX(),e.getY()); if(id>0)editMatch(id);}}); refresh();
    }
    public void refresh(){ Tournament selected=(Tournament)tournament.getSelectedItem(); tournament.removeAllItems(); for(Tournament t:tournaments.findAll()) tournament.addItem(t); if(selected!=null) for(int i=0;i<tournament.getItemCount();i++) if(tournament.getItemAt(i).getId()==selected.getId()) tournament.setSelectedIndex(i); loadBoard(); }
    private java.util.List<BracketMatch> matches(){ java.util.List<BracketMatch> out=new ArrayList<>(); Tournament t=(Tournament)tournament.getSelectedItem(); if(t!=null)for(BracketMatch m:dao.findAll())if(m.getTournamentId()==t.getId())out.add(m); out.sort(Comparator.comparingInt(BracketPanel::roundNo).thenComparingInt(BracketMatch::getId)); return out; }
    private static int roundNo(BracketMatch m){try{return Integer.parseInt(m.getRound().replaceAll("[^0-9]",""));}catch(Exception e){return 1;}}
    private void loadBoard(){ Tournament t=(Tournament)tournament.getSelectedItem(); board.setData(t==null?new ArrayList<>():matches()); }
    private String teamName(BracketMatch m, boolean first){String name=first?m.getTeamAName():m.getTeamBName(); if(name!=null&&!name.trim().isEmpty())return name; int id=first?m.getTeamAId():m.getTeamBId(); Team t=teams.find(id); return id<=0?"Menunggu pemenang":t==null?"Tim tidak ditemukan":t.getName();}
    private void addManualMatch(){
        Tournament t=(Tournament)tournament.getSelectedItem(); if(t==null){message("Tambahkan turnamen terlebih dahulu.");return;}
        JTextField round=Ui.field(); round.setText("Babak 1"); JTextField a=Ui.field(),b=Ui.field();
        JPanel form=new JPanel(new GridLayout(0,2,8,8)); form.add(new JLabel("Nama babak"));form.add(round);form.add(new JLabel("Tim pertama"));form.add(a);form.add(new JLabel("Tim kedua"));form.add(b);
        if(JOptionPane.showConfirmDialog(this,form,"Tambah Pertandingan",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return;
        String r=round.getText().trim(),ta=a.getText().trim(),tb=b.getText().trim();
        if(r.isEmpty()){message("Nama babak harus diisi.");return;} if(ta.isEmpty()||tb.isEmpty()){message("Nama kedua tim harus diisi.");return;} if(ta.equalsIgnoreCase(tb)){message("Nama tim harus berbeda.");return;}
        dao.insert(new BracketMatch(0,t.getId(),r,ta,tb,0,0,false));loadBoard();
    }
    private void deleteSelected(){int id=board.getSelectedMatchId();if(id<=0){message("Pilih pertandingan pada bagan yang ingin dihapus.");return;}if(JOptionPane.showConfirmDialog(this,"Hapus pertandingan yang dipilih?","Konfirmasi",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION){dao.delete(id);loadBoard();}}
    private BracketMatch matchInRound(int round,int index){java.util.List<BracketMatch> list=matches();int n=0;for(BracketMatch m:list)if(roundNo(m)==round){if(n++==index)return m;}return null;}
    private void editSelected(){int id=board.getSelectedMatchId();if(id<=0){message("Klik salah satu kotak pertandingan pada bagan.");return;}editMatch(id);}
    private void editMatch(int id){
        BracketMatch m=dao.findById(id);if(m==null)return;
        JTextField round=Ui.field(); round.setText(m.getRound()); JTextField a=Ui.field(),b=Ui.field(); a.setText(teamName(m,true)); b.setText(teamName(m,false));
        JTextField sa=new JTextField(m.isPlayed()?String.valueOf(m.getScoreA()):"",4),sb=new JTextField(m.isPlayed()?String.valueOf(m.getScoreB()):"",4);
        JPanel p=new JPanel(new GridLayout(0,2,8,8));p.add(new JLabel("Babak"));p.add(round);p.add(new JLabel("Tim pertama"));p.add(a);p.add(new JLabel("Tim kedua"));p.add(b);p.add(new JLabel("Skor tim pertama"));p.add(sa);p.add(new JLabel("Skor tim kedua"));p.add(sb);
        if(JOptionPane.showConfirmDialog(this,p,"Atur Pertandingan",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE)!=JOptionPane.OK_OPTION)return;
        String ta=a.getText().trim(),tb=b.getText().trim(),r=round.getText().trim();
        if(r.isEmpty()){message("Nama babak harus diisi.");return;}if(ta.isEmpty()||tb.isEmpty()){message("Nama kedua tim harus diisi.");return;}if(ta.equalsIgnoreCase(tb)){message("Nama tim harus berbeda.");return;}
        String x=sa.getText().trim(),y=sb.getText().trim();boolean played=!x.isEmpty()||!y.isEmpty();int scoreA=0,scoreB=0;
        if(played){try{scoreA=Integer.parseInt(x);scoreB=Integer.parseInt(y);if(scoreA<0||scoreB<0||scoreA==scoreB){message("Skor harus angka 0 atau lebih dan tidak boleh seri.");return;}}catch(NumberFormatException ex){message("Skor harus berupa angka.");return;}}
        m.setRound(r);m.setTeamAId(0);m.setTeamBId(0);m.setTeamAName(ta);m.setTeamBName(tb);m.setScoreA(scoreA);m.setScoreB(scoreB);m.setPlayed(played);dao.update(m);loadBoard();
    }
    private void message(String s){JOptionPane.showMessageDialog(this,s,"TourneyHub",JOptionPane.INFORMATION_MESSAGE);}

    private class BracketBoard extends JPanel {
        private static final long serialVersionUID=1L; private java.util.List<BracketMatch> data=new ArrayList<>(); private final Map<Integer,Rectangle> hit=new HashMap<>(); private int selected=-1; private final int cardW=190,cardH=66,gapX=85;
        BracketBoard(){setOpaque(true);setBackground(Theme.CARD);setPreferredSize(new Dimension(900,560));}
        void setData(java.util.List<BracketMatch> value){data=value;selected=-1;int max=1;for(BracketMatch m:data)max=Math.max(max,roundNo(m));int first=0;for(BracketMatch m:data)if(roundNo(m)==1)first++;int h=Math.max(560,Math.max(1,first)*112+90);setPreferredSize(new Dimension(240+max*(cardW+gapX),h));revalidate();repaint();}
        int getSelectedMatchId(){return selected;}
        int matchAt(int x,int y){for(Map.Entry<Integer,Rectangle> e:hit.entrySet())if(e.getValue().contains(x,y)){selected=e.getKey();repaint();return selected;}return -1;}
        protected void paintComponent(Graphics g){super.paintComponent(g);Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);hit.clear();int rounds=1;for(BracketMatch m:data)rounds=Math.max(rounds,roundNo(m));int first=0;for(BracketMatch m:data)if(roundNo(m)==1)first++;int baseY=48;g2.setFont(new Font("SansSerif",Font.BOLD,13));
            for(int r=1;r<=rounds;r++){g2.setColor(Theme.TEXT);g2.drawString(roundTitle(r),24+(r-1)*(cardW+gapX),25);java.util.List<BracketMatch> list=new ArrayList<>();for(BracketMatch m:data)if(roundNo(m)==r)list.add(m);list.sort(Comparator.comparingInt(BracketMatch::getId));int spacing=(int)(Math.max(112,(first*112.0)/Math.max(1,list.size())));for(int i=0;i<list.size();i++){BracketMatch m=list.get(i);int x=24+(r-1)*(cardW+gapX);int y=baseY+i*spacing+(spacing-cardH)/2;Rectangle rect=new Rectangle(x,y,cardW,cardH);hit.put(m.getId(),rect);if(r<rounds){java.util.List<BracketMatch> nextList=new ArrayList<>();for(BracketMatch n:data)if(roundNo(n)==r+1)nextList.add(n);nextList.sort(Comparator.comparingInt(BracketMatch::getId));if(!nextList.isEmpty()){int ns=(int)Math.max(112,(first*112.0)/nextList.size());int targetY=baseY+(i/2)*ns+(ns-cardH)/2+cardH/2;g2.setColor(Theme.BORDER);int mid=y+cardH/2;int elbow=x+cardW+gapX/2;g2.drawLine(x+cardW,mid,elbow,mid);g2.drawLine(elbow,mid,elbow,targetY);g2.drawLine(elbow,targetY,x+cardW+gapX,targetY);}}
                    g2.setColor(m.getId()==selected?Theme.ACCENT:Theme.BORDER);g2.fillRoundRect(x,y,cardW,cardH,12,12);g2.setColor(m.getId()==selected?Theme.ACCENT:Theme.CARD);g2.fillRoundRect(x+1,y+1,cardW-2,cardH-2,11,11);g2.setColor(Theme.TEXT);g2.setFont(new Font("SansSerif",Font.BOLD,11));g2.drawString(trim(teamName(m,true),23),x+10,y+21);g2.drawString(trim(teamName(m,false),23),x+10,y+48);g2.setColor(Theme.ACCENT);g2.setFont(new Font("SansSerif",Font.BOLD,11));String score=m.isPlayed()?m.getScoreA()+" - "+m.getScoreB():"VS";g2.drawString(score,x+cardW-43,y+37);
                }}if(data.isEmpty()){g2.setColor(Theme.MUTED);g2.setFont(new Font("SansSerif",Font.BOLD,16));g2.drawString("Belum ada pertandingan. Klik Tambah Pertandingan untuk menyusun bagan sendiri.",30,70);}g2.dispose();}
        private String roundTitle(int r){return "BABAK "+r;}
        private String trim(String s,int n){return s.length()>n?s.substring(0,n-1)+"…":s;}
    }
}
