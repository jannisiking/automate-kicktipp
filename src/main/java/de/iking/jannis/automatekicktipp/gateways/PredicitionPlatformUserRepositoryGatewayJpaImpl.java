package de.iking.jannis.automatekicktipp.gateways;

import de.iking.jannis.automatekicktipp.entities.PredictionPlatformUser;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PredicitionPlatformUserRepositoryGatewayJpaImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.PredicitionPlatformUserRepositoryGateway {
    @Override
    public List<PredictionPlatformUser> getAllUsersForPredictionPlatform() {
        log.info("Get user for prediction platform from database via jpa!");
        return null;
    }
}
