package tourneyhub.controller;

import tourneyhub.dao.BracketDao;
import tourneyhub.dao.ProofDao;
import tourneyhub.dao.RegistrationDao;
import tourneyhub.dao.TeamDao;
import tourneyhub.dao.TournamentDao;
import tourneyhub.dao.AnnouncementDao;
import tourneyhub.dao.UserDao;

/** Merakit semua DAO dan controller satu kali, lalu dibagikan ke View. */
public class AppContext {
    public final UserDao userDao = new UserDao();
    public final TournamentDao tournamentDao = new TournamentDao();
    public final TeamDao teamDao = new TeamDao();
    public final RegistrationDao registrationDao = new RegistrationDao();
    public final BracketDao bracketDao = new BracketDao();
    public final ProofDao proofDao = new ProofDao();

    public final AuthController auth = new AuthController(userDao);
    public final TournamentController tournaments = new TournamentController(tournamentDao, registrationDao, auth);
    public final TeamController teams = new TeamController(teamDao, registrationDao, auth);
    public final RegistrationController registrations =
            new RegistrationController(registrationDao, tournamentDao, teamDao, proofDao, auth);
    public final BracketController brackets = new BracketController(bracketDao, registrationDao, tournamentDao, auth);
    public final AnnouncementDao announcementDao = new AnnouncementDao();
    public final AnnouncementController announcements = new AnnouncementController(announcementDao, auth);
    public final StandingController standings = new StandingController(brackets);
}
