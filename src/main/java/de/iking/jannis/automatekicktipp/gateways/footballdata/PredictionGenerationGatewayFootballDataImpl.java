package de.iking.jannis.automatekicktipp.gateways.footballdata;

import de.iking.jannis.automatekicktipp.entities.FootballLeague;
import de.iking.jannis.automatekicktipp.entities.Match;
import de.iking.jannis.automatekicktipp.entities.MatchPrediction;
import de.iking.jannis.automatekicktipp.entities.Season;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

@Service
@Slf4j
public class PredictionGenerationGatewayFootballDataImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.PredictionGenerationGateway {

    private final RestClient restClient;
    private final PredictionGenerationGatewayFootballDataMapper predictionGenerationGatewayFootballDataMapper;
    private final FootballDataApiConfigurationProperties footballDataApiConfigurationProperties;

    public PredictionGenerationGatewayFootballDataImpl(
            RestClient.Builder restClientBuilder,
            PredictionGenerationGatewayFootballDataMapper predictionGenerationGatewayFootballDataMapper,
            FootballDataApiConfigurationProperties footballDataApiConfigurationProperties
    ) {
        this.restClient = restClientBuilder.build();
        this.predictionGenerationGatewayFootballDataMapper = predictionGenerationGatewayFootballDataMapper;
        this.footballDataApiConfigurationProperties = footballDataApiConfigurationProperties;
    }

    @Override
    public List<MatchPrediction> getPredicionsForMatches(List<Match> matchesOfMatchday) {
        List<FootballLeague> distinctLeagues = matchesOfMatchday.stream().map(Match::footballLeague).distinct().toList();
        List<Integer> distinctMatchdays = matchesOfMatchday.stream().map(Match::matchday).toList();
        List<Season> distinctSeasons = matchesOfMatchday.stream().map(Match::season).toList();

        if(distinctLeagues.size()!=1) throw new IllegalArgumentException("Handling of this is not implemented because no usage of this method should produce such input");
        if(distinctMatchdays.size()!=1) throw new IllegalArgumentException("Handling of this is not implemented because no usage of this method should produce such input");
        if(distinctSeasons.size()!=1) throw new IllegalArgumentException("Handling of this is not implemented because no usage of this method should produce such input");

        TableResponse.Standing totalStanding = getTotalTableStandingFromFootballDataApi(distinctSeasons.getFirst(), distinctMatchdays.getFirst(), distinctLeagues.getFirst());
        log.info("Getting Predictions from kicktipp!");
        return null;
    }

    private TableResponse.Standing getTotalTableStandingFromFootballDataApi(Season season, int matchday, FootballLeague footballLeague) {
        String uri = String.format("https://api.football-data.org/v4/competitions/%s/standings?season=%d&matchday=%d",
                predictionGenerationGatewayFootballDataMapper.footballLeagueToApiName(footballLeague),
                season.getStartOfSeason(),
                matchday
                );

        return restClient.get().uri(uri)
                .header("X-Auth-Token", this.footballDataApiConfigurationProperties.getApiKey())
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(TableResponse.class)
                .standings().stream()
                .filter(standing -> standing.type().equals("TOTAL"))
                .findAny().orElseThrow();
    }


    public record TableResponse(
            List<Standing> standings
    ){
        public record Standing(
                List<TableEntry> table,
                String type
        ){

            public record TableEntry(
                    Team team,
                    int playedGames,
                    int won,
                    int draw,
                    int lost,
                    int points,
                    int goalsFor,
                    int goalsAgainst
            ){

                public record Team(
                        String name,
                        String shortName,
                        String tla
                ){

                }
            }
        }
    }

    @Mapper
    public static abstract class PredictionGenerationGatewayFootballDataMapper{

        @ValueMapping(source = "BUNDESLIGA_1", target = "BL1")
        @ValueMapping(source = "BUNDESLIGA_2", target = "BL2")
        @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = MappingConstants.THROW_EXCEPTION)
        abstract String footballLeagueToApiName(FootballLeague footballLeague);
    }
}
