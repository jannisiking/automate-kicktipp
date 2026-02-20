package de.iking.jannis.automatekicktipp.gateways.kicktipp;

import de.iking.jannis.automatekicktipp.entities.MatchPrediction;
import de.iking.jannis.automatekicktipp.entities.PredictionLeague;
import de.iking.jannis.automatekicktipp.entities.PredictionPlatformUser;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PredictionPlatformGatewayKicktippImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.PredictionPlatformGateway {

    @Override
    public List<PredictionLeague> getPredictionLeaguesForPredictionPlatformUser(PredictionPlatformUser predictionPlatformUser) {
        return List.of();
    }

    @Override
    public void placePredictionsOnPlatform(List<MatchPrediction> matchPredictions) {
        log.info("Place predictions on kicktipp!");
    }
}
