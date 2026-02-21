package de.iking.jannis.automatekicktipp.gateways.configproperties;

import de.iking.jannis.automatekicktipp.entities.FootballLeague;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;

@ConfigurationProperties("prediction-leagues")
@Configuration
@Data
public class PredictionLeaguesOfPlatformUsersConfigurationProperties {
    private Map<String, List<PredictionLeaguesOfPlatformUserConfigurationProperties>> leagues;

    @Data
    public static class PredictionLeaguesOfPlatformUserConfigurationProperties {
        private String name;
        private FootballLeague footballLeague;
        private Integer seasonStart;
    }
}
