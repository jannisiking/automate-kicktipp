package de.iking.jannis.automatekicktipp.entities;

public record PredictionLeague(
        String name,
        FootballLeagueId footballLeagueId,
        Season season
) {
}
