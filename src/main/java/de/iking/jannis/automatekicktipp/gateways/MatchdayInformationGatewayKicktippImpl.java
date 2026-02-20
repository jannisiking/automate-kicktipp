package de.iking.jannis.automatekicktipp.gateways;

import de.iking.jannis.automatekicktipp.entities.FootballLeagueId;
import de.iking.jannis.automatekicktipp.entities.Match;
import de.iking.jannis.automatekicktipp.entities.Season;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatchdayInformationGatewayKicktippImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.MatchdayInformationGateway {
    @Override
    public List<Match> getMatchesOfUpcomingMatchday(FootballLeagueId footballLeagueId, Season season) {

        return null;
    }
}
