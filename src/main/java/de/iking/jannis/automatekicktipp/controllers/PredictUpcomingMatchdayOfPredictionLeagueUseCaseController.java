package de.iking.jannis.automatekicktipp.controllers;

import de.iking.jannis.automatekicktipp.usecases.PredictUpcomingMatchdayOfPredictionLeagueUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("usecases/predict-upcoming-matchday-of-prediction-league")
@RequiredArgsConstructor
public class PredictUpcomingMatchdayOfPredictionLeagueUseCaseController {

    private final PredictUpcomingMatchdayOfPredictionLeagueUseCase predictUpcomingMatchdayOfPredictionLeagueUseCase;

    @PostMapping
    public void predictUpcomingMatchdayOfPredictionLeague(){
        predictUpcomingMatchdayOfPredictionLeagueUseCase.predictUpcomingMatchdayOfPredictionLeague();
    }
}
