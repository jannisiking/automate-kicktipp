package de.iking.jannis.automatekicktipp.gateways.email;

import de.iking.jannis.automatekicktipp.entities.MatchPrediction;
import de.iking.jannis.automatekicktipp.entities.PredictionLeague;
import de.iking.jannis.automatekicktipp.entities.PredictionPlatformUser;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PredictionPlatformUserNotificationGatewayEmailImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.PredictionPlatformUserNotificationGateway {

    private final JavaMailSender emailSender;

    private final EmailConfigurationProperties emailConfigurationProperties;

    @Override
    public void notifyPredictionPlatformUser(PredictionPlatformUser predictionPlatformUser, HashMap<PredictionLeague, List<MatchPrediction>> successFullPlacedPredictionsPerPredictionLeague, HashMap<PredictionLeague, Exception> exceptionsOfFailedPredictionLeagues) {
        MimeMessage message = emailSender.createMimeMessage();

        String subjectLine = createSubjectLine(predictionPlatformUser, successFullPlacedPredictionsPerPredictionLeague, exceptionsOfFailedPredictionLeagues);
        String bodyText = createBodyHtmlText(successFullPlacedPredictionsPerPredictionLeague, exceptionsOfFailedPredictionLeagues);

        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            helper.setFrom(emailConfigurationProperties.getSenderEmail());
            helper.setTo(predictionPlatformUser.notificationEmail());
            helper.setSubject(subjectLine);
            helper.setText(bodyText, true);
        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }

        emailSender.send(message);
    }

    private String createBodyHtmlText(HashMap<PredictionLeague, List<MatchPrediction>> successfulPlacedPredictionsPerPredictionLeague, HashMap<PredictionLeague, Exception> exceptionsOfFailedPredictionLeagues) {
        StringBuilder stringBuilder = new StringBuilder();

        stringBuilder.append("<h2>Erfolgreich getippt: </h2>");
        for(Map.Entry<PredictionLeague, List<MatchPrediction>> entry : successfulPlacedPredictionsPerPredictionLeague.entrySet()){
            stringBuilder.append("<h3>").append(entry.getKey().name()).append("</h3>");
            stringBuilder.append("<ul>");
            for (MatchPrediction matchPrediction: entry.getValue()){
                stringBuilder.append("<li>");
                stringBuilder.append(matchPrediction.match().homeFootballTeam()).append(" ").append(matchPrediction.predictedHomeTeamGoals()).append(" : ").append(matchPrediction.predictedAwayTeamGoals()).append(" ").append(matchPrediction.match().awayFootballTeam());
                stringBuilder.append("</li>");
            }
            stringBuilder.append("</ul>");
        }

        stringBuilder.append("<h2>Fehlgeschlagene Tippligen: </h2>");
        for(Map.Entry<PredictionLeague, Exception> entry : exceptionsOfFailedPredictionLeagues.entrySet()){
            stringBuilder.append("<h3>").append(entry.getKey().name()).append("</h3>");
            stringBuilder.append("<p>").append(entry.getValue().toString()).append("</p>");
        }

        return stringBuilder.toString();
    }

    private String createSubjectLine(PredictionPlatformUser predictionPlatformUser, HashMap<PredictionLeague, List<MatchPrediction>> successFullPlacedPredictionsPerPredictionLeague, HashMap<PredictionLeague, Exception> exceptionsOfFailedPredictionLeagues) {
        StringBuilder stringBuilder = new StringBuilder();
        if(!successFullPlacedPredictionsPerPredictionLeague.isEmpty() && exceptionsOfFailedPredictionLeagues.isEmpty()) stringBuilder.append("✅ Neue Predictions wurden ohne Fehler eingetragen");
        if(!successFullPlacedPredictionsPerPredictionLeague.isEmpty() && !exceptionsOfFailedPredictionLeagues.isEmpty()) stringBuilder.append("⚠️ Neue Predictions wurden teilweile mit Fehlern eingetragen");
        if(successFullPlacedPredictionsPerPredictionLeague.isEmpty() && !exceptionsOfFailedPredictionLeagues.isEmpty()) stringBuilder.append("❌ Neue Predictions wurden versucht einzutragen, alle ohne Erfolg");
        stringBuilder.append(" für Benutzer ");
        stringBuilder.append(predictionPlatformUser.username());
        return stringBuilder.toString();
    }
}
