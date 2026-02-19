package de.iking.jannis.automatekicktipp.usecases;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PredictUpcomingMatchdayOfPredictionLeagueUseCase {

    private final PredictionGenerationGateway predictionGenerationGateway;
    private final PredicitionPlatformUserRepositoryGateway predicitionPlatformUserRepositoryGateway;
    private final PredictionPlatformGateway predictionPlatformGateway;

    public void predictUpcomingMatchdayOfPredictionLeague(){
        predictionGenerationGateway.getPredicionsForMatchday();
        predicitionPlatformUserRepositoryGateway.getUserForPredictionPlatform();
        predictionPlatformGateway.placePredictionsOnPlatform();
    }

    public interface PredictionGenerationGateway {
        void getPredicionsForMatchday();
    }

    public interface PredicitionPlatformUserRepositoryGateway {
        void getUserForPredictionPlatform();
    }

    public interface PredictionPlatformGateway {
        void placePredictionsOnPlatform();
    }
}