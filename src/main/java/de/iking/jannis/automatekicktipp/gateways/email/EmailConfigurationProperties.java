package de.iking.jannis.automatekicktipp.gateways.email;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties("email")
@Data
public class EmailConfigurationProperties {
    private String senderEmail;

}
