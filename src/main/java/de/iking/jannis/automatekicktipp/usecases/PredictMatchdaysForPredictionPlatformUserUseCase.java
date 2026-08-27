package de.iking.jannis.automatekicktipp.usecases;

import de.iking.jannis.automatekicktipp.entities.Match;
import de.iking.jannis.automatekicktipp.entities.MatchPrediction;
import de.iking.jannis.automatekicktipp.entities.PredictionLeague;
import de.iking.jannis.automatekicktipp.entities.PredictionPlatformUser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PredictMatchdaysForPredictionPlatformUserUseCase {

    private final PredictionGenerationGateway predictionGenerationGateway;
    private final PredicitionPlatformUserRepositoryGateway predicitionPlatformUserRepositoryGateway;
    private final PredictionPlatformGateway predictionPlatformGateway;
    private final PredictionPlatformUserNotificationGateway predictionPlatformUserNotificationGateway;

    public void predictAllUpcomingMatchdaysForAllPredictionLeaguesForAllPlatformUsers() {
        List<PredictionPlatformUser> predictionPlatformUsers = predicitionPlatformUserRepositoryGateway.getAllPredictionPlatformUsers();
        for (PredictionPlatformUser predictionPlatformUser : predictionPlatformUsers) {
            predictAllUpcomingMatchdaysForAllPredictionLeaguesForPlatformUser(predictionPlatformUser);
        }
    }

    private void predictAllUpcomingMatchdaysForAllPredictionLeaguesForPlatformUser(PredictionPlatformUser predictionPlatformUser) {
        HashMap<PredictionLeague, List<MatchPrediction>> successFullPlacedPredictionsPerPredictionLeague = new HashMap<>();
        HashMap<PredictionLeague, Exception> exceptionsOfFailedPredictionLeagues = new HashMap<>();
        for (PredictionLeague predictionLeague : predictionPlatformUser.predictionLeagues()) {
            try {
                List<MatchPrediction> predictedMatches = predictUnpredictedMatchesForPredictionLeagueOfPredictionPlatformUser(predictionPlatformUser, predictionLeague);
                log.debug("{} matches predicted", predictedMatches.size());
                if (!predictedMatches.isEmpty()) {
                    successFullPlacedPredictionsPerPredictionLeague.put(predictionLeague, predictedMatches);
                }
            } catch (Exception e) {
                exceptionsOfFailedPredictionLeagues.put(predictionLeague, e);
            }
        }
        if (!successFullPlacedPredictionsPerPredictionLeague.isEmpty() || !exceptionsOfFailedPredictionLeagues.isEmpty()) {
            predictionPlatformUserNotificationGateway.notifyPredictionPlatformUser(predictionPlatformUser, successFullPlacedPredictionsPerPredictionLeague, exceptionsOfFailedPredictionLeagues);
        }
    }

    private List<MatchPrediction> predictUnpredictedMatchesForPredictionLeagueOfPredictionPlatformUser(PredictionPlatformUser predictionPlatformUser, PredictionLeague predictionLeague) {
        List<Match> matchesToPredict = predictionPlatformGateway.getUnpredictedMatchesOfUpcomingMatchday(predictionPlatformUser, predictionLeague);
        log.debug("{} unpredicted matches of upcoming matchday found", matchesToPredict.size());
        if (matchesToPredict.isEmpty()) return Collections.emptyList();

        List<MatchPrediction> matchPredictions = predictionGenerationGateway.getPredicionsForMatches(matchesToPredict);
        log.debug("{} predictions generated", matchPredictions.size());
        if (matchPredictions.isEmpty()) return Collections.emptyList();

        predictionPlatformGateway.placePredictionsOnPlatform(matchPredictions, predictionPlatformUser, predictionLeague);
        return matchPredictions; // IMPROVEMENT -> MAYBE RETURN DETAILED RESULT IF ONLY SOME MATCHPREDICTIONS FAIL
    }

    public interface PredictionGenerationGateway {
        List<MatchPrediction> getPredicionsForMatches(List<Match> matchesOfMatchday);
    }

    public interface PredicitionPlatformUserRepositoryGateway {
        List<PredictionPlatformUser> getAllPredictionPlatformUsers();
    }

    public interface PredictionPlatformGateway {
        void placePredictionsOnPlatform(List<MatchPrediction> matchPredictions, PredictionPlatformUser predictionPlatformUser, PredictionLeague predictionLeague);

        List<Match> getUnpredictedMatchesOfUpcomingMatchday(PredictionPlatformUser predictionPlatformUser, PredictionLeague predictionLeague);
    }

    public interface PredictionPlatformUserNotificationGateway {
        void notifyPredictionPlatformUser(PredictionPlatformUser predictionPlatformUser, HashMap<PredictionLeague, List<MatchPrediction>> successFullPlacedPredictionsPerPredictionLeague, HashMap<PredictionLeague, Exception> exceptionsOfFailedPredictionLeagues);
    }
}