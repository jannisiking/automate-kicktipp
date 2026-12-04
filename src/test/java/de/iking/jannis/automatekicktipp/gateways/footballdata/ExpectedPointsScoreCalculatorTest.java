package de.iking.jannis.automatekicktipp.gateways.footballdata;

import de.iking.jannis.automatekicktipp.gateways.footballdata.ExpectedPointsScoreCalculator.Score;
import de.iking.jannis.automatekicktipp.gateways.footballdata.ExpectedPointsScoreCalculator.TeamStats;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpectedPointsScoreCalculatorTest {

    @Test
    void pointsFollowStandardScoring() {
        assertEquals(4, ExpectedPointsScoreCalculator.points(2, 1, 2, 1));
        assertEquals(3, ExpectedPointsScoreCalculator.points(2, 1, 3, 2));
        assertEquals(3, ExpectedPointsScoreCalculator.points(1, 1, 2, 2));
        assertEquals(2, ExpectedPointsScoreCalculator.points(2, 0, 4, 1));
        assertEquals(0, ExpectedPointsScoreCalculator.points(1, 0, 0, 1));
    }

    @Test
    void balancedMatchPredictsLowScoringResult() {
        Score score = ExpectedPointsScoreCalculator.findScoreWithHighestExpectedPoints(1.3, 1.2);

        assertTrue(score.homeGoals() <= 2 && score.awayGoals() <= 2);
    }

    @Test
    void strongHomeTeamIsPredictedToWin() {
        TeamStats strong = new TeamStats(10, 30, 5);
        TeamStats weak = new TeamStats(10, 8, 25);

        Score score = ExpectedPointsScoreCalculator.calculateBestScore(strong, weak, 1.5);

        assertTrue(score.homeGoals() > score.awayGoals());
    }

    @Test
    void noGamesPlayedStillYieldsFavouriteForHomeTeam() {
        TeamStats unknown = new TeamStats(0, 0, 0);

        Score score = ExpectedPointsScoreCalculator.calculateBestScore(unknown, unknown, 1.5);

        assertTrue(score.homeGoals() >= score.awayGoals());
    }
}
