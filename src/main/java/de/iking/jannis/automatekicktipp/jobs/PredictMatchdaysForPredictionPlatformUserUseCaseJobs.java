package de.iking.jannis.automatekicktipp.jobs;

import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PredictMatchdaysForPredictionPlatformUserUseCaseJobs {

    private final PredictMatchdaysForPredictionPlatformUserUseCase predictMatchdaysForPredictionPlatformUserUseCase;

    @Scheduled(cron = "${jobs.predictAllUpcomingMatchdaysForAllPredictionLeaguesForAllPlatformUsers}")
    public void predictAllUpcomingMatchdaysForAllPredictionLeaguesForAllPlatformUsers(){
        predictMatchdaysForPredictionPlatformUserUseCase.predictAllUpcomingMatchdaysForAllPredictionLeaguesForAllPlatformUsers();
    }
}
