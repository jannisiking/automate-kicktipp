package de.iking.jannis.automatekicktipp.usecases;

import de.iking.jannis.automatekicktipp.entities.Match;
import de.iking.jannis.automatekicktipp.entities.MatchPrediction;
import de.iking.jannis.automatekicktipp.entities.PredictionLeague;
import de.iking.jannis.automatekicktipp.entities.PredictionPlatformUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PredictMatchdaysForPredictionPlatformUserUseCase {

    private final PredictionGenerationGateway predictionGenerationGateway;
    private final PredicitionPlatformUserRepositoryGateway predicitionPlatformUserRepositoryGateway;
    private final PredictionPlatformGateway predictionPlatformGateway;
    private final PredictionPlatformUserNotificationGateway predictionPlatformUserNotificationGateway;

    public void predictAllUpcomingMatchdaysForAllPredictionLeaguesForAllPlatformUsers() {
        List<PredictionPlatformUser> predictionPlatformUsers = predicitionPlatformUserRepositoryGateway.getAllPredictionPlatformUsers();
        for (PredictionPlatformUser predictionPlatformUser : predictionPlatformUsers) {
            HashMap<PredictionLeague, List<MatchPrediction>> successFullPlacedPredictionsPerPredictionLeague = new HashMap<>();
            HashMap<PredictionLeague, Exception> exceptionsOfFailedPredictionLeagues = new HashMap<>();
            for (PredictionLeague predictionLeague : predictionPlatformUser.predictionLeagues()) {
                try {
                    List<Match> matchesToPredict = predictionPlatformGateway.getUnpredictedMatchesOfUpcomingMatchday(predictionPlatformUser, predictionLeague);
                    if (!matchesToPredict.isEmpty()) {
                        List<MatchPrediction> matchPredictions = predictionGenerationGateway.getPredicionsForMatches(matchesToPredict);
                        if (!matchPredictions.isEmpty()) {
                            predictionPlatformGateway.placePredictionsOnPlatform(matchPredictions, predictionPlatformUser, predictionLeague);
                        }
                        successFullPlacedPredictionsPerPredictionLeague.put(predictionLeague, matchPredictions); // IMPROVEMENT -> MAYBE RETURN DETAILED RESULT IF ONLY SOME MATCHPREDICTIONS FAIL
                    }
                } catch (Exception e) {
                    exceptionsOfFailedPredictionLeagues.put(predictionLeague, e);
                }
            }
            if (!successFullPlacedPredictionsPerPredictionLeague.isEmpty() || !exceptionsOfFailedPredictionLeagues.isEmpty()) {
                predictionPlatformUserNotificationGateway.notifyPredictionPlatformUser(predictionPlatformUser, successFullPlacedPredictionsPerPredictionLeague, exceptionsOfFailedPredictionLeagues);
            }
        }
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