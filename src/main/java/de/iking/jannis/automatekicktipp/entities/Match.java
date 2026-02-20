package de.iking.jannis.automatekicktipp.entities;

public record Match(
        FootballLeagueId footballLeagueId,
        Season season,
        int matchday,
        TeamId homeTeamId,
        TeamId awayTeamId
) {
}
