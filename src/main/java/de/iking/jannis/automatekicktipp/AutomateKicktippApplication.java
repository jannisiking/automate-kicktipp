package de.iking.jannis.automatekicktipp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AutomateKicktippApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutomateKicktippApplication.class, args);
    }

}
