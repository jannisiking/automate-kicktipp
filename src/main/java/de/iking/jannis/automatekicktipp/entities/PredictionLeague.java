package de.iking.jannis.automatekicktipp.entities;

public record PredictionLeague(
        String name,
        FootballLeague footballLeague,
        Season season
) {
}
