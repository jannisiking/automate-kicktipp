package de.iking.jannis.automatekicktipp.controllers;

import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("usecases/predict-upcoming-matchday-of-prediction-league")
@RequiredArgsConstructor
@Profile("local")
public class PredictMatchdaysForPredictionPlatformUserUseCaseController {

    private final PredictMatchdaysForPredictionPlatformUserUseCase predictMatchdaysForPredictionPlatformUserUseCase;

    @PostMapping
    public void predictAllUpcomingMatchdaysForAllPredictionLeaguesForAllPlatformUsers(){
        predictMatchdaysForPredictionPlatformUserUseCase.predictAllUpcomingMatchdaysForAllPredictionLeaguesForAllPlatformUsers();
    }
}
