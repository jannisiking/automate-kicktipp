package de.iking.jannis.automatekicktipp.entities;

public record MatchPrediction(
        Match match,
        int predictedHomeTeamGoals,
        int predictedAwayTeamGoals
) {
}
