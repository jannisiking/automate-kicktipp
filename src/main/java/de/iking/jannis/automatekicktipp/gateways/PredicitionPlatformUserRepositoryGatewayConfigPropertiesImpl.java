package de.iking.jannis.automatekicktipp.gateways;

import de.iking.jannis.automatekicktipp.entities.PredictionPlatformUser;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Service;

import java.util.List;

import static de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase.*;

@Service
@RequiredArgsConstructor
public class PredicitionPlatformUserRepositoryGatewayConfigPropertiesImpl implements PredicitionPlatformUserRepositoryGateway {

    private final PredictionPlatformUsersConfigurationProperties predictionPlatformUsersConfigurationProperties;
    private final PredictionplatformUserMapper predictionplatformUserMapper;

    @Override
    public List<PredictionPlatformUser> getAllPredictionPlatformUsers() {
        List<PredictionPlatformUsersConfigurationProperties.PredictionPlatformUserPropeties> users = predictionPlatformUsersConfigurationProperties.getUsers();
        return users.stream().map(predictionplatformUserMapper::toEntity).toList();
    }

    @Mapper
    abstract static class PredictionplatformUserMapper{
        abstract PredictionPlatformUser toEntity(PredictionPlatformUsersConfigurationProperties.PredictionPlatformUserPropeties predictionPlatformUserPropeties);
    }
}
