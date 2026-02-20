package de.iking.jannis.automatekicktipp.entities;

public record Match(
        FootballLeague footballLeague,
        Season season,
        int matchday,
        TeamId homeTeamId,
        TeamId awayTeamId
) {
}
