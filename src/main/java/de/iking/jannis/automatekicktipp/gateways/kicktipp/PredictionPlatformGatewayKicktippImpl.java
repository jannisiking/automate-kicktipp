package de.iking.jannis.automatekicktipp.gateways.kicktipp;

import de.iking.jannis.automatekicktipp.entities.*;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.cookie.BasicCookieStore;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.support.ClassicRequestBuilder;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.jspecify.annotations.NonNull;
import org.mapstruct.*;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PredictionPlatformGatewayKicktippImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.PredictionPlatformGateway {

    private final PredictionPlatformGatewayMapper predictionPlatformGatewayMapper;

    @Override
    public void placePredictionsOnPlatform(List<MatchPrediction> matchPredictions, PredictionPlatformUser predictionPlatformUser, PredictionLeague predictionLeague) {
        BasicCookieStore basicCookieStore = new BasicCookieStore();

        try (CloseableHttpClient closeableHttpClient = HttpClients.custom().setDefaultCookieStore(basicCookieStore).build()) {
            getHttpClientLoggedIn(predictionPlatformUser, closeableHttpClient);


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<Match> getUnpredictedMatchesOfUpcomingMatchday(PredictionPlatformUser predictionPlatformUser, PredictionLeague predictionLeague) {
        BasicCookieStore basicCookieStore = new BasicCookieStore();
        try (CloseableHttpClient closeableHttpClient = HttpClients.custom().setDefaultCookieStore(basicCookieStore).build()) {
            getHttpClientLoggedIn(predictionPlatformUser, closeableHttpClient);
            Document htmlDocument = getTippabgabeJsoupDocument(predictionLeague, closeableHttpClient);
            List<KicktippPredictionEntry> kicktippPredictionEntries = parseKicktippPredictionEntriesFromHtmlDocument(htmlDocument);
            int matchday = parseMatchdayFromHtmlDocument(htmlDocument);
            return mapUnpredictedKicktippPredictionEntriesToMatches(predictionLeague, kicktippPredictionEntries, matchday);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private @NonNull List<Match> mapUnpredictedKicktippPredictionEntriesToMatches(PredictionLeague predictionLeague, List<KicktippPredictionEntry> kicktippPredictionEntries, int matchday) {
        return kicktippPredictionEntries.stream()
                .filter(entry -> entry.homeTeamGoals() == null || entry.awayTeamGoals() == null)
                .map(entry -> predictionPlatformGatewayMapper.mapKicktippPredictionEntryToMatch(
                        entry,
                        predictionLeague.season(),
                        matchday,
                        predictionLeague.footballLeague()
                ))
                .toList();
    }

    private static @NonNull Document getTippabgabeJsoupDocument(PredictionLeague predictionLeague, CloseableHttpClient closeableHttpClient) throws IOException {
        String tippAbgabeUrl = String.format("https://www.kicktipp.de/%s/tippabgabe", predictionLeague.name());
        ClassicHttpRequest getMatchesOfCurrentMatchdayHttpRequest = ClassicRequestBuilder.get(tippAbgabeUrl)
                .build();

        Document htmlDocument = closeableHttpClient.execute(getMatchesOfCurrentMatchdayHttpRequest, response -> {
            HttpEntity responseEntity = response.getEntity();
            InputStream responseContentStream = responseEntity.getContent();
            InputStreamReader inputStreamReader = new InputStreamReader(responseContentStream);
            try (BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {
                String htmlDocumentAsString = bufferedReader.lines().collect(Collectors.joining());
                return Jsoup.parse(htmlDocumentAsString);
            }
        });
        return htmlDocument;
    }

    private static void getHttpClientLoggedIn(PredictionPlatformUser predictionPlatformUser, CloseableHttpClient closeableHttpClient) throws IOException {
        ClassicHttpRequest postLoginHttpRequest = ClassicRequestBuilder.post("https://www.kicktipp.de/info/profil/loginaction")
                .setEntity(new UrlEncodedFormEntity(Arrays.asList(
                        new BasicNameValuePair("kennung", predictionPlatformUser.username()),
                        new BasicNameValuePair("passwort", predictionPlatformUser.password()))))
                .build();

        closeableHttpClient.execute(postLoginHttpRequest, response -> {
            System.out.println(response.getCode() + " " + response.getReasonPhrase());
            return null;
        });
    }

    private int parseMatchdayFromHtmlDocument(Document htmlDocument) {
        String spieltagIntexAsString = htmlDocument.select("input[name=spieltagIndex]").val();
        return Integer.parseInt(spieltagIntexAsString);
    }

    private List<KicktippPredictionEntry> parseKicktippPredictionEntriesFromHtmlDocument(Document htmlDocument) {
        ArrayList<KicktippPredictionEntry> result = new ArrayList<>();
        Elements tableRowElements = htmlDocument.select("tr:not(.label)");

        for(Element tableRowElement : tableRowElements){
            if(tableRowElement.select(".nichttippbar").isEmpty()){
                Elements teamNamesOfRow = tableRowElement.select(".nw:not(.kicktipp-time):not(.quoten)");
                Elements predictedGoalInputsOfRow = tableRowElement.select("input[inputmode]");

                Element predictedHomeGoalsInput = predictedGoalInputsOfRow.get(0);
                Element predictedAwayGoalsInput = predictedGoalInputsOfRow.get(1);
                Integer predictedHomeGoals = null;
                Integer predictedAwayGoals = null;

                if(!predictedHomeGoalsInput.val().isBlank()){
                    predictedHomeGoals = Integer.parseInt(predictedHomeGoalsInput.val());
                }
                if(!predictedAwayGoalsInput.val().isBlank()){
                    predictedAwayGoals = Integer.parseInt(predictedAwayGoalsInput.val());
                }


                result.add(new KicktippPredictionEntry(
                        teamNamesOfRow.get(0).text(),
                        teamNamesOfRow.get(1).text(),
                        predictedHomeGoals,
                        predictedAwayGoals
                ));
            }
        }
        return result;
    }


    @Mapper
    abstract static class PredictionPlatformGatewayMapper {
        @Named("footballTeamNameMapper")
        @ValueMapping(source = "FSV Mainz 05", target = "MAINZ")
        @ValueMapping(source = "Hamburger SV", target = "HAMBURG")
        @ValueMapping(source = "FC Bayern München", target = "BAYERN")
        @ValueMapping(source = "Eintracht Frankfurt", target = "FRANKFURT")
        @ValueMapping(source = "1. FC Köln", target = "KOELN")
        @ValueMapping(source = "1899 Hoffenheim", target = "HOFFENHEIM")
        @ValueMapping(source = "VfL Wolfsburg", target = "WOLFSBURG")
        @ValueMapping(source = "FC Augsburg", target = "AUGSBURG")
        @ValueMapping(source = "1. FC Union Berlin", target = "UNION_BERLIN")
        @ValueMapping(source = "Bayer 04 Leverkusen", target = "LEVERKUSEN")
        @ValueMapping(source = "RB Leipzig", target = "LEIPZIG")
        @ValueMapping(source = "Borussia Dortmund", target = "DORTMUND")
        @ValueMapping(source = "SC Freiburg", target = "FREIBURG")
        @ValueMapping(source = "Bor. Mönchengladbach", target = "GLADBACH")
        @ValueMapping(source = "FC St. Pauli", target = "PAULI")
        @ValueMapping(source = "Werder Bremen", target = "BREMEN")
        @ValueMapping(source = "1. FC Heidenheim 1846", target = "HEIDENHEIM")
        @ValueMapping(source = "VfB Stuttgart", target = "STUTTGART")
        @ValueMapping(source = MappingConstants.ANY_UNMAPPED, target = MappingConstants.THROW_EXCEPTION)
        abstract FootballTeam mapStringToFootballTeam(String teamName);


        @Mapping(target = "season", source = "season")
        @Mapping(target = "matchday", source = "matchday")
        @Mapping(target = "footballLeague", source = "footballLeague")
        @Mapping(target = "homeFootballTeam", source = "kicktippPredictionEntry.homeTeamName", qualifiedByName = "footballTeamNameMapper")
        @Mapping(target = "awayFootballTeam", source = "kicktippPredictionEntry.awayTeamName", qualifiedByName = "footballTeamNameMapper")
        abstract Match mapKicktippPredictionEntryToMatch(
                KicktippPredictionEntry kicktippPredictionEntry,
                Season season,
                int matchday,
                FootballLeague footballLeague
        );
    }

    public record KicktippPredictionEntry(
            String homeTeamName,
            String awayTeamName,
            @Nullable Integer homeTeamGoals,
            @Nullable Integer awayTeamGoals
    ) {
    }
}
