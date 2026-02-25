package de.iking.jannis.automatekicktipp.entities;

public record PredictionPlatformUser(
        String username,
        String password,
        String notificationEmail
) {
}
