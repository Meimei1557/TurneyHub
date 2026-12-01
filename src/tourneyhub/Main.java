package tourneyhub;

import javax.swing.SwingUtilities;
import tourneyhub.controller.RegistrationController;
import tourneyhub.controller.TeamController;
import tourneyhub.controller.TournamentController;
import tourneyhub.dao.RegistrationDao;
import tourneyhub.dao.TeamDao;
import tourneyhub.dao.TournamentDao;
import tourneyhub.dao.BracketDao;
import tourneyhub.util.SeedData;
import tourneyhub.view.MainFrame;
import tourneyhub.view.ui.Theme;

/** Titik masuk aplikasi TourneyHub. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                Theme.install();

                // Model/DAO
                TournamentDao tournamentDao = new TournamentDao();
                TeamDao teamDao = new TeamDao();
                RegistrationDao registrationDao = new RegistrationDao();
                BracketDao bracketDao = new BracketDao();

                // Controller
                TournamentController tc = new TournamentController(tournamentDao, registrationDao);
                TeamController teamC = new TeamController(teamDao, registrationDao);
                RegistrationController rc = new RegistrationController(registrationDao, tournamentDao, teamDao);

                SeedData.seedIfEmpty(tc, teamC, rc);

                // View
                new MainFrame(tc, teamC, rc, bracketDao).setVisible(true);
            }
        });
    }
}
