package de.iking.jannis.automatekicktipp.entities;

import java.util.List;

public record PredictionPlatformUser(
        String username,
        String password,
        String notificationEmail,
        List<PredictionLeague> predictionLeagues
) {
}
