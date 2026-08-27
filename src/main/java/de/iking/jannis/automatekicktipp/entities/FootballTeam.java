package de.iking.jannis.automatekicktipp.entities;

// IMPROVEMENT -> THIS SHOULD BE DYNAMICALLY CHANGEABLE IN A DATABASE -> IF WEB UI IS IMPLEMENTED
public enum FootballTeam {
    MAINZ(FootballLeague.BUNDESLIGA_1),
    HAMBURG(FootballLeague.BUNDESLIGA_1),
    BAYERN(FootballLeague.BUNDESLIGA_1),
    FRANKFURT(FootballLeague.BUNDESLIGA_1),
    KOELN(FootballLeague.BUNDESLIGA_1),
    HOFFENHEIM(FootballLeague.BUNDESLIGA_1),
    AUGSBURG(FootballLeague.BUNDESLIGA_1),
    UNION_BERLIN(FootballLeague.BUNDESLIGA_1),
    LEVERKUSEN(FootballLeague.BUNDESLIGA_1),
    LEIPZIG(FootballLeague.BUNDESLIGA_1),
    DORTMUND(FootballLeague.BUNDESLIGA_1),
    FREIBURG(FootballLeague.BUNDESLIGA_1),
    GLADBACH(FootballLeague.BUNDESLIGA_1),
    BREMEN(FootballLeague.BUNDESLIGA_1),
    STUTTGART(FootballLeague.BUNDESLIGA_1),
    ELVERSBERG(FootballLeague.BUNDESLIGA_1),
    SCHALKE(FootballLeague.BUNDESLIGA_1),
    PADERBORN(FootballLeague.BUNDESLIGA_1);

     final FootballLeague league;

     FootballTeam(FootballLeague footballLeague){
         this.league = footballLeague;
     }
}
