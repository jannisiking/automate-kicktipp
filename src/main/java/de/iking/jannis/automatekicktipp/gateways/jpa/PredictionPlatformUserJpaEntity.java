package de.iking.jannis.automatekicktipp.gateways.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public record PredictionPlatformUserJpaEntity(
        @Id String username,
        String password
) {
}
