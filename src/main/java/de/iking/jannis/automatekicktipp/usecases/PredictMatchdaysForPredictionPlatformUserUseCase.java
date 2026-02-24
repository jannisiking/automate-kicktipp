package de.iking.jannis.automatekicktipp.usecases;

import de.iking.jannis.automatekicktipp.entities.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PredictMatchdaysForPredictionPlatformUserUseCase {

    private final PredictionGenerationGateway predictionGenerationGateway;
    private final PredicitionPlatformUserRepositoryGateway predicitionPlatformUserRepositoryGateway;
    private final PredictionPlatformGateway predictionPlatformGateway;
    private final PredictionLeagueGateway predictionLeagueGateway;

    public void predictAllUpcomingMatchdaysForAllPredictionLeaguesForAllPlatformUsers(){
        List<PredictionPlatformUser> predictionPlatformUsers = predicitionPlatformUserRepositoryGateway.getAllPredictionPlatformUsers();
        for(PredictionPlatformUser predictionPlatformUser : predictionPlatformUsers){
            List<PredictionLeague> predictionLeaguesOfPlatformUser = predictionLeagueGateway.getPredictionLeaguesForPredictionPlatformUser(predictionPlatformUser);
            for (PredictionLeague predictionLeague : predictionLeaguesOfPlatformUser) {
                List<Match> matchesToPredict = predictionPlatformGateway.getUnpredictedMatchesOfUpcomingMatchday(predictionPlatformUser, predictionLeague);
                List<MatchPrediction> matchPredictions = predictionGenerationGateway.getPredicionsForMatches(matchesToPredict);
                predictionPlatformGateway.placePredictionsOnPlatform(matchPredictions, predictionPlatformUser, predictionLeague);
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

    public interface PredictionLeagueGateway {
        List<PredictionLeague> getPredictionLeaguesForPredictionPlatformUser(PredictionPlatformUser predictionPlatformUser);
    }
}