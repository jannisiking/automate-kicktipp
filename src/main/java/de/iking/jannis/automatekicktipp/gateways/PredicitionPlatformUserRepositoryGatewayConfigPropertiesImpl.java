package de.iking.jannis.automatekicktipp.gateways;

import de.iking.jannis.automatekicktipp.entities.PredictionLeague;
import de.iking.jannis.automatekicktipp.entities.PredictionPlatformUser;
import de.iking.jannis.automatekicktipp.entities.Season;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.stereotype.Service;

import java.util.List;

import static de.iking.jannis.automatekicktipp.gateways.PredictionPlatformUsersConfigurationProperties.*;
import static de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase.*;

@Service
@RequiredArgsConstructor
public class PredicitionPlatformUserRepositoryGatewayConfigPropertiesImpl implements PredicitionPlatformUserRepositoryGateway {

    private final PredictionPlatformUsersConfigurationProperties predictionPlatformUsersConfigurationProperties;
    private final PredictionplatformUserMapper predictionplatformUserMapper;

    @Override
    public List<PredictionPlatformUser> getAllPredictionPlatformUsers() {
        List<PredictionPlatformUserPropeties> users = predictionPlatformUsersConfigurationProperties.getUsers();
        return users.stream().map(predictionplatformUserMapper::toEntity).toList();
    }

    @Mapper
    abstract static class PredictionplatformUserMapper{

        @Mapping(target = "predictionLeagues", source = "leagues")
        abstract PredictionPlatformUser toEntity(PredictionPlatformUserPropeties predictionPlatformUserPropeties);

        @Mapping(target = "season", source = "seasonStart", qualifiedByName = "seasonMapper")
        abstract PredictionLeague toPredictionLeague(PredictionPlatformUserPropeties.PredictionPlatformUserLeagueProperties leagues);

        @Named("seasonMapper")
        Season toSeason(int seasonStart){
            return Season.fromStartYear(seasonStart);
        }
    }
}
