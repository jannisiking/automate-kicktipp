package de.iking.jannis.automatekicktipp.gateways.footballdata;

import de.iking.jannis.automatekicktipp.entities.*;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;

// TODO: REFACTOREN NACH CLEAN CODE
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
        if(matchesOfMatchday.isEmpty()) return Collections.emptyList();

        List<FootballLeague> distinctLeagues = matchesOfMatchday.stream().map(Match::footballLeague).distinct().toList();
        List<Integer> distinctMatchdays = matchesOfMatchday.stream().map(Match::matchday).distinct().toList();
        List<Season> distinctSeasons = matchesOfMatchday.stream().map(Match::season).distinct().toList();

        if(distinctLeagues.size()!=1) throw new IllegalArgumentException("Handling of this is not implemented because no usage of this method should produce such input");
        if(distinctMatchdays.size()!=1) throw new IllegalArgumentException("Handling of this is not implemented because no usage of this method should produce such input");
        if(distinctSeasons.size()!=1) throw new IllegalArgumentException("Handling of this is not implemented because no usage of this method should produce such input");

        TableResponse.Standing totalStanding = getTotalTableStandingFromFootballDataApi(distinctSeasons.getFirst(), distinctMatchdays.getFirst(), distinctLeagues.getFirst());

        return matchesOfMatchday.stream().map(match -> this.createMatchPredictionForMatch(match, totalStanding)).toList();
    }

    private MatchPrediction createMatchPredictionForMatch(Match match, TableResponse.Standing totalStanding) {
        TableResponse.Standing.TableEntry homeTeamTableEntry = totalStanding
                .table()
                .stream()
                .filter(tableEntry -> tableEntry.team().tla().equals(predictionGenerationGatewayFootballDataMapper.footballTeamToApiTlaName(match.homeFootballTeam())))
                .findAny()
                .orElseThrow();

        TableResponse.Standing.TableEntry awayTeamTableEntry = totalStanding
                .table()
                .stream()
                .filter(tableEntry -> tableEntry.team().tla().equals(predictionGenerationGatewayFootballDataMapper.footballTeamToApiTlaName(match.awayFootballTeam())))
                .findAny()
                .orElseThrow();

        double leagueAverageGoalsPerTeamAndGame = calculateLeagueAverageGoalsPerTeamAndGame(totalStanding);

        ExpectedPointsScoreCalculator.Score score = ExpectedPointsScoreCalculator.calculateBestScore(
                toTeamStats(homeTeamTableEntry),
                toTeamStats(awayTeamTableEntry),
                leagueAverageGoalsPerTeamAndGame
        );

        return new MatchPrediction(match, score.homeGoals(), score.awayGoals());
    }

    private static ExpectedPointsScoreCalculator.TeamStats toTeamStats(TableResponse.Standing.TableEntry tableEntry) {
        return new ExpectedPointsScoreCalculator.TeamStats(tableEntry.playedGames(), tableEntry.goalsFor(), tableEntry.goalsAgainst());
    }

    private static double calculateLeagueAverageGoalsPerTeamAndGame(TableResponse.Standing totalStanding) {
        int totalGoals = totalStanding.table().stream().mapToInt(TableResponse.Standing.TableEntry::goalsFor).sum();
        int totalGames = totalStanding.table().stream().mapToInt(TableResponse.Standing.TableEntry::playedGames).sum();
        return totalGames > 0 ? totalGoals / (double) totalGames : ExpectedPointsScoreCalculator.DEFAULT_AVERAGE_GOALS_PER_TEAM_AND_GAME;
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
                    int position,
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

        @ValueMapping(source = "MAINZ", target = "M05")
        @ValueMapping(source = "HAMBURG", target = "HSV")
        @ValueMapping(source = "BAYERN", target = "FCB")
        @ValueMapping(source = "FRANKFURT", target = "SGE")
        @ValueMapping(source = "KOELN", target = "KOE")
        @ValueMapping(source = "HOFFENHEIM", target = "TSG")
        @ValueMapping(source = "AUGSBURG", target = "FCA")
        @ValueMapping(source = "UNION_BERLIN", target = "UNB")
        @ValueMapping(source = "LEVERKUSEN", target = "B04")
        @ValueMapping(source = "LEIPZIG", target = "RBL")
        @ValueMapping(source = "DORTMUND", target = "BVB")
        @ValueMapping(source = "FREIBURG", target = "SCF")
        @ValueMapping(source = "GLADBACH", target = "BMG")
        @ValueMapping(source = "BREMEN", target = "SVW")
        @ValueMapping(source = "STUTTGART", target = "VFB")
        @ValueMapping(source = "SCHALKE", target = "S04")
        @ValueMapping(source = "ELVERSBERG", target = "ELV")
        @ValueMapping(source = "PADERBORN", target = "SCP")
        @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = MappingConstants.THROW_EXCEPTION)
        abstract String footballTeamToApiTlaName(FootballTeam footballTeam);
    }
}
