package de.iking.jannis.automatekicktipp.gateways;

import de.iking.jannis.automatekicktipp.usecases.PredictUpcomingMatchdayOfPredictionLeagueUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PredictionGenerationGatewayKicktippImpl implements PredictUpcomingMatchdayOfPredictionLeagueUseCase.PredictionGenerationGateway {
    @Override
    public void getPredicionsForMatchday() {
        // Here a separate, technical user should be used to get the predictions from kicktipp
        // By separating this from the actual placing of the predictions, it makes it easier
        // to implement connections to other prediction-APIs that may be better in the future
        log.info("Getting Predictions from kicktipp!");
    }
}
