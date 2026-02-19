package de.iking.jannis.automatekicktipp.usecases;

import org.springframework.stereotype.Service;

@Service
public class PredictUpcomingMatchdayOfPredictionLeagueUseCase {

    private PredictionGenerationGateway predictionGenerationGateway;
    private PredictionPlatformGateway predictionPlatformGateway;

    public void predictUpcomingMatchdayOfPredictionLeague(){
        predictionGenerationGateway.getPredicionsForMatchday();
        predictionPlatformGateway.placePredictionsOnPlatform();
    }

    private interface PredictionGenerationGateway {
        void getPredicionsForMatchday();
    }

    private interface PredictionPlatformGateway {
        void placePredictionsOnPlatform();
    }
}