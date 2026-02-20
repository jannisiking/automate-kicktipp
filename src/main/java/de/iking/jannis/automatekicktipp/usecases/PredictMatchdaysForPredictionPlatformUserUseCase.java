package de.iking.jannis.automatekicktipp.usecases;

import de.iking.jannis.automatekicktipp.entities.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PredictMatchdaysForPredictionPlatformUserUseCase {

    private final MatchdayInformationGateway matchdayInformationGateway;
    private final PredictionGenerationGateway predictionGenerationGateway;
    private final PredicitionPlatformUserRepositoryGateway predicitionPlatformUserRepositoryGateway;
    private final PredictionPlatformGateway predictionPlatformGateway;
    private final PredictionLeagueGateway predictionLeagueGateway;

    public void predictAllUpcomingMatchdaysForAllPredictionLeaguesForAllPlatformUsers(){
        List<PredictionPlatformUser> predictionPlatformUsers = predicitionPlatformUserRepositoryGateway.getAllPredictionPlatformUsers();
        for(PredictionPlatformUser predictionPlatformUser : predictionPlatformUsers){
            List<PredictionLeague> predictionLeaguesOfPlatformUser = predictionLeagueGateway.getPredictionLeaguesForPredictionPlatformUser(predictionPlatformUser);
            for (PredictionLeague predictionLeague : predictionLeaguesOfPlatformUser) {
                // Improvement -> if multiple platformUsers are on this system, getting matchdayInformation and predictions should handled once for all users instead of in loop
                List<Match> matchesOfMatchday = matchdayInformationGateway.getMatchesOfUpcomingMatchday(predictionLeague.footballLeague(), predictionLeague.season());
                List<MatchPrediction> matchPredictions = predictionGenerationGateway.getPredicionsForMatches(matchesOfMatchday);
                predictionPlatformGateway.placePredictionsOnPlatform(matchPredictions);
            }
        }
    }

    public interface MatchdayInformationGateway {
        List<Match> getMatchesOfUpcomingMatchday(FootballLeague footballLeague, Season season);
    }

    public interface PredictionGenerationGateway {
        List<MatchPrediction> getPredicionsForMatches(List<Match> matchesOfMatchday);
    }

    public interface PredicitionPlatformUserRepositoryGateway {
        List<PredictionPlatformUser> getAllPredictionPlatformUsers();
    }

    public interface PredictionPlatformGateway {
        void placePredictionsOnPlatform(List<MatchPrediction> matchPredictions);
    }

    public interface PredictionLeagueGateway {
        List<PredictionLeague> getPredictionLeaguesForPredictionPlatformUser(PredictionPlatformUser predictionPlatformUser);
    }
}