package de.iking.jannis.automatekicktipp.gateways.footballdata;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("football-data-api")
@Data
public class FootballDataApiConfigurationProperties {
    private String apiKey;
}
