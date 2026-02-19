package de.iking.jannis.automatekicktipp.gateways;

import de.iking.jannis.automatekicktipp.usecases.PredictUpcomingMatchdayOfPredictionLeagueUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PredicitionPlatformUserRepositoryGatewayJpaImpl implements PredictUpcomingMatchdayOfPredictionLeagueUseCase.PredicitionPlatformUserRepositoryGateway {
    @Override
    public void getUserForPredictionPlatform() {
        log.info("Get user for prediction platform from database via jpa!");
    }
}
