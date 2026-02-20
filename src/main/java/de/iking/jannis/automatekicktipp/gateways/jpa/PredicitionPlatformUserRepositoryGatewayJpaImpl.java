package de.iking.jannis.automatekicktipp.gateways.jpa;

import de.iking.jannis.automatekicktipp.entities.PredictionPlatformUser;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Mapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PredicitionPlatformUserRepositoryGatewayJpaImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.PredicitionPlatformUserRepositoryGateway {

    private final PredictionPlatformUserJpaRepository predictionPlatformUserJpaRepository;
    private final PredictionPlatformUserMapper predictionPlatformUserMapper;

    @Override
    public List<PredictionPlatformUser> getAllPredictionPlatformUsers() {
        List<PredictionPlatformUserJpaEntity> allJpaEntities = predictionPlatformUserJpaRepository.findAll();
        return allJpaEntities.stream().map(predictionPlatformUserMapper::toPredictionPlatformUser).toList();
    }

    @Mapper
    abstract static class PredictionPlatformUserMapper{
        abstract PredictionPlatformUser toPredictionPlatformUser(PredictionPlatformUserJpaEntity jpaEntity);
    }
}
