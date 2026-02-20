package de.iking.jannis.automatekicktipp.gateways.kicktipp;

import de.iking.jannis.automatekicktipp.entities.Match;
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
    public void placePredictionsOnPlatform(List<MatchPrediction> matchPredictions) {
        log.info("Place predictions on kicktipp!");
    }

    @Override
    public List<Match> getMatchesOfMatchdayToPredict(PredictionPlatformUser predictionPlatformUser, PredictionLeague predictionLeague) {
        return List.of();
    }
}
