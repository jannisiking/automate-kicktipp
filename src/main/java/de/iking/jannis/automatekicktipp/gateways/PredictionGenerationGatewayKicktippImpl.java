package de.iking.jannis.automatekicktipp.gateways;

import de.iking.jannis.automatekicktipp.entities.Match;
import de.iking.jannis.automatekicktipp.entities.MatchPrediction;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PredictionGenerationGatewayKicktippImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.PredictionGenerationGateway {
    @Override
    public List<MatchPrediction> getPredicionsForMatches(List<Match> matchesOfMatchday) {
        // Here a separate, technical user should be used to get the predictions from kicktipp
        // By separating this from the actual placing of the predictions, it makes it easier
        // to implement connections to other prediction-APIs that may be better in the future
        log.info("Getting Predictions from kicktipp!");
        return null;
    }
}
