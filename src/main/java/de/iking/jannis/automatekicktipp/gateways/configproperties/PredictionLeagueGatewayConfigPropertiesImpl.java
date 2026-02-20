package de.iking.jannis.automatekicktipp.gateways.configproperties;

import de.iking.jannis.automatekicktipp.entities.FootballLeague;
import de.iking.jannis.automatekicktipp.entities.PredictionLeague;
import de.iking.jannis.automatekicktipp.entities.PredictionPlatformUser;
import de.iking.jannis.automatekicktipp.entities.Season;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.stereotype.Service;

import java.util.List;

import static de.iking.jannis.automatekicktipp.gateways.configproperties.PredictionLeaguesOfPlatformUsersConfigurationProperties.*;


@Service
@RequiredArgsConstructor
public class PredictionLeagueGatewayConfigPropertiesImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.PredictionLeagueGateway {

    private final PredictionLeaguesOfPlatformUsersConfigurationProperties predictionLeaguesOfPlatformUsersConfigurationProperties;
    private final PredictionLeagueMapper predictionLeagueMapper;

    @Override
    public List<PredictionLeague> getPredictionLeaguesForPredictionPlatformUser(PredictionPlatformUser predictionPlatformUser) {
        List<PredictionLeaguesOfPlatformUserConfigurationProperties> predictionLeaguesOfPlatformUserConfigurationProperties = predictionLeaguesOfPlatformUsersConfigurationProperties.getLeagues().get(predictionPlatformUser.username());
        return predictionLeaguesOfPlatformUserConfigurationProperties.stream().map(predictionLeagueMapper::toEntity).toList();
    }

    @Mapper
    public abstract static class PredictionLeagueMapper{
        abstract PredictionLeague toEntity(PredictionLeaguesOfPlatformUserConfigurationProperties predictionLeaguesOfPlatformUserConfigurationProperties);

        Season map(String value){
            return new Season(value);
        }
    }
}
