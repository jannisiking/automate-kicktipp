package de.iking.jannis.automatekicktipp.gateways.footballdata;

/**
 * Estimates expected goals with a Poisson model and picks the score with the highest expected prediction platform points.
 */
final class ExpectedPointsScoreCalculator {

    static final int POINTS_EXACT_RESULT = 4;
    static final int POINTS_GOAL_DIFFERENCE = 3;
    static final int POINTS_TENDENCY = 2;

    static final double DEFAULT_AVERAGE_GOALS_PER_TEAM_AND_GAME = 1.5;

    private static final double HOME_ADVANTAGE_FACTOR = 1.15;
    private static final double AWAY_DISADVANTAGE_FACTOR = 0.87;
    // Pulls strengths towards the league average while few games have been played
    private static final double SHRINKAGE_GAMES = 5.0;
    private static final int MAX_GOALS_DISTRIBUTION = 10;
    private static final int MAX_GOALS_PREDICTION = 6;

    private ExpectedPointsScoreCalculator() {
    }

    record TeamStats(int playedGames, int goalsFor, int goalsAgainst) {
    }

    record Score(int homeGoals, int awayGoals) {
    }

    static Score calculateBestScore(TeamStats homeTeam, TeamStats awayTeam, double leagueAverageGoalsPerTeamAndGame) {
        double expectedHomeGoals = leagueAverageGoalsPerTeamAndGame * HOME_ADVANTAGE_FACTOR
                * attackStrength(homeTeam, leagueAverageGoalsPerTeamAndGame)
                * defenseWeakness(awayTeam, leagueAverageGoalsPerTeamAndGame);
        double expectedAwayGoals = leagueAverageGoalsPerTeamAndGame * AWAY_DISADVANTAGE_FACTOR
                * attackStrength(awayTeam, leagueAverageGoalsPerTeamAndGame)
                * defenseWeakness(homeTeam, leagueAverageGoalsPerTeamAndGame);

        return findScoreWithHighestExpectedPoints(expectedHomeGoals, expectedAwayGoals);
    }

    static Score findScoreWithHighestExpectedPoints(double expectedHomeGoals, double expectedAwayGoals) {
        double[] homeDistribution = poissonDistribution(expectedHomeGoals);
        double[] awayDistribution = poissonDistribution(expectedAwayGoals);

        Score bestScore = new Score(0, 0);
        double bestExpectedPoints = -1;
        for (int predictedHome = 0; predictedHome <= MAX_GOALS_PREDICTION; predictedHome++) {
            for (int predictedAway = 0; predictedAway <= MAX_GOALS_PREDICTION; predictedAway++) {
                double expectedPoints = 0;
                for (int actualHome = 0; actualHome <= MAX_GOALS_DISTRIBUTION; actualHome++) {
                    for (int actualAway = 0; actualAway <= MAX_GOALS_DISTRIBUTION; actualAway++) {
                        expectedPoints += homeDistribution[actualHome] * awayDistribution[actualAway]
                                * points(predictedHome, predictedAway, actualHome, actualAway);
                    }
                }
                if (expectedPoints > bestExpectedPoints) {
                    bestExpectedPoints = expectedPoints;
                    bestScore = new Score(predictedHome, predictedAway);
                }
            }
        }
        return bestScore;
    }

    static int points(int predictedHome, int predictedAway, int actualHome, int actualAway) {
        if (predictedHome == actualHome && predictedAway == actualAway) return POINTS_EXACT_RESULT;
        if (Integer.signum(predictedHome - predictedAway) != Integer.signum(actualHome - actualAway)) return 0;
        if (predictedHome - predictedAway == actualHome - actualAway) return POINTS_GOAL_DIFFERENCE;
        return POINTS_TENDENCY;
    }

    private static double attackStrength(TeamStats team, double leagueAverage) {
        return shrink(team.playedGames(), team.goalsFor(), leagueAverage);
    }

    private static double defenseWeakness(TeamStats team, double leagueAverage) {
        return shrink(team.playedGames(), team.goalsAgainst(), leagueAverage);
    }

    private static double shrink(int playedGames, int goals, double leagueAverage) {
        if (playedGames <= 0 || leagueAverage <= 0) return 1.0;
        double rawStrength = (goals / (double) playedGames) / leagueAverage;
        double weight = playedGames / (playedGames + SHRINKAGE_GAMES);
        return weight * rawStrength + (1 - weight);
    }

    private static double[] poissonDistribution(double expectedGoals) {
        double lambda = Math.max(expectedGoals, 0.05);
        double[] distribution = new double[MAX_GOALS_DISTRIBUTION + 1];
        distribution[0] = Math.exp(-lambda);
        for (int goals = 1; goals <= MAX_GOALS_DISTRIBUTION; goals++) {
            distribution[goals] = distribution[goals - 1] * lambda / goals;
        }
        return distribution;
    }
}
