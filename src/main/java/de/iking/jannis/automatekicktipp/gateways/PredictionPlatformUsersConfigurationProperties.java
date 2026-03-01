package de.iking.jannis.automatekicktipp.gateways;

import de.iking.jannis.automatekicktipp.entities.FootballLeague;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
@ConfigurationProperties("prediction-platform")
@Data
public class PredictionPlatformUsersConfigurationProperties {
    private List<PredictionPlatformUserPropeties> users;

    @Data
    public static class PredictionPlatformUserPropeties {
        private String username;
        private String password;
        private String notificationEmail;
        private List<PredictionPlatformUserLeagueProperties> leagues;

        @Data
        public static class PredictionPlatformUserLeagueProperties {
            private String name;
            private FootballLeague footballLeague;
            private Integer seasonStart;
        }
    }
}
