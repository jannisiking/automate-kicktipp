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
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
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
            Document htmlDocument = getTippabgabeJsoupDocument(predictionLeague, closeableHttpClient);
            List<KicktippPredictionEntry> kicktippPredictionEntries = parseKicktippPredictionEntriesFromHtmlDocument(htmlDocument);
            log.debug("{} prediction entries found", kicktippPredictionEntries.size());
            String tipperId = parseTipperIdFromTippabgabeJsoupDocument(htmlDocument);
            String tippsaisonId = parseTippsaisonIdFromTippabgabeJsoupDocument(htmlDocument);
            List<ClassicHttpRequest> postKicktippPredictionsRequests = createPostKicktippPredictionsRequest(kicktippPredictionEntries, matchPredictions, tipperId, tippsaisonId, predictionLeague);
            sendAllPostKicktippPredictionRequests(postKicktippPredictionsRequests, closeableHttpClient);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private String parseTippsaisonIdFromTippabgabeJsoupDocument(Document htmlDocument) {
        return htmlDocument.select("input[name=tippsaisonId]").val();
    }

    private String parseTipperIdFromTippabgabeJsoupDocument(Document htmlDocument) {
        return htmlDocument.select("input[name=tipperId]").val();
    }

    private static void sendAllPostKicktippPredictionRequests(List<ClassicHttpRequest> postKicktippPredictionsRequests, CloseableHttpClient closeableHttpClient) {
        postKicktippPredictionsRequests.forEach(request -> {
            try {
                closeableHttpClient.execute(request, response -> {
                    System.out.println(response.getCode() + " " + response.getReasonPhrase());
                    return null;
                });
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private List<ClassicHttpRequest> createPostKicktippPredictionsRequest(
            List<KicktippPredictionEntry> kicktippPredictionEntries,
            List<MatchPrediction> matchPredictions,
            String tipperId,
            String tippsaisonId,
            PredictionLeague predictionLeague
    ) {
        HashMap<Integer, List<MatchPrediction>> matchpredictionsPerMatchday = new HashMap<>();
        for(MatchPrediction matchPrediction : matchPredictions){
            if(!matchpredictionsPerMatchday.containsKey(matchPrediction.match().matchday())){
                matchpredictionsPerMatchday.put(matchPrediction.match().matchday(), new ArrayList<>());
            }
            matchpredictionsPerMatchday.get(matchPrediction.match().matchday()).add(matchPrediction);
        }

        ArrayList<ClassicHttpRequest> postTippabgabeRequests = new ArrayList<>();
        for (Map.Entry<Integer, List<MatchPrediction>> matchPredictionsOfMatchday : matchpredictionsPerMatchday.entrySet()){
            ArrayList<BasicNameValuePair> formEntries = new ArrayList<>();

            for(MatchPrediction matchPrediction: matchPredictionsOfMatchday.getValue()){
                KicktippPredictionEntry kicktippPredictionEntry = findKicktippPredictionEntryForMatchPrediction(kicktippPredictionEntries, matchPrediction);
                formEntries.add(new BasicNameValuePair("spieltippForms[%s].tippAbgegeben".formatted(kicktippPredictionEntry.spieltippFormsId), "true"));
                formEntries.add(new BasicNameValuePair("spieltippForms[%s].heimTipp".formatted(kicktippPredictionEntry.spieltippFormsId), String.valueOf(matchPrediction.predictedHomeTeamGoals())));
                formEntries.add(new BasicNameValuePair("spieltippForms[%s].gastTipp".formatted(kicktippPredictionEntry.spieltippFormsId), String.valueOf(matchPrediction.predictedAwayTeamGoals())));
            }

            formEntries.add(new BasicNameValuePair("tipperId", tipperId));
            formEntries.add(new BasicNameValuePair("spieltagIndex", matchPredictionsOfMatchday.getKey().toString()));
            formEntries.add(new BasicNameValuePair("bonus", "false"));
            formEntries.add(new BasicNameValuePair("tippsaisonId", tippsaisonId));
            formEntries.add(new BasicNameValuePair("submitbutton", ""));

            ClassicHttpRequest postTippabgabeRequest = ClassicRequestBuilder.post("https://www.kicktipp.de/%s/tippabgabe".formatted(predictionLeague.name().toLowerCase()))
                    .setEntity(new UrlEncodedFormEntity(formEntries))
                    .build();
            postTippabgabeRequests.add(postTippabgabeRequest);
        }

        return postTippabgabeRequests;
    }

    private KicktippPredictionEntry findKicktippPredictionEntryForMatchPrediction(List<KicktippPredictionEntry> kicktippPredictionEntries, MatchPrediction matchPrediction) {
        return kicktippPredictionEntries.stream()
                .filter(kicktippPredictionEntry -> predictionPlatformGatewayMapper.mapStringToFootballTeam(kicktippPredictionEntry.homeTeamName()).equals(matchPrediction.match().homeFootballTeam()))
                .filter(kicktippPredictionEntry -> predictionPlatformGatewayMapper.mapStringToFootballTeam(kicktippPredictionEntry.awayTeamName()).equals(matchPrediction.match().awayFootballTeam()))
                .findAny()
                .orElseThrow();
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

        return closeableHttpClient.execute(getMatchesOfCurrentMatchdayHttpRequest, response -> {
            HttpEntity responseEntity = response.getEntity();
            InputStream responseContentStream = responseEntity.getContent();
            InputStreamReader inputStreamReader = new InputStreamReader(responseContentStream);
            try (BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {
                String htmlDocumentAsString = bufferedReader.lines().collect(Collectors.joining());
                return Jsoup.parse(htmlDocumentAsString);
            }
        });
    }

    private static void getHttpClientLoggedIn(PredictionPlatformUser predictionPlatformUser, CloseableHttpClient closeableHttpClient) throws IOException {
        ClassicHttpRequest postLoginHttpRequest = ClassicRequestBuilder.post("https://www.kicktipp.de/info/profil/loginaction")
                .setEntity(new UrlEncodedFormEntity(Arrays.asList(
                        new BasicNameValuePair("kennung", predictionPlatformUser.username()),
                        new BasicNameValuePair("passwort", predictionPlatformUser.password()))))
                .build();

        closeableHttpClient.execute(postLoginHttpRequest, response -> null);
    }

    private int parseMatchdayFromHtmlDocument(Document htmlDocument) {
        String spieltagIntexAsString = htmlDocument.select("input[name=spieltagIndex]").val();
        return Integer.parseInt(spieltagIntexAsString);
    }

    private List<KicktippPredictionEntry> parseKicktippPredictionEntriesFromHtmlDocument(Document htmlDocument) {
        ArrayList<KicktippPredictionEntry> result = new ArrayList<>();
        Elements tableRowElements = htmlDocument.select("#tippabgabeSpiele tr:has(.kicktipp-tippabgabe)");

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

                String spieltippFormsId = getSpieltippFormsIdFromTableRowElement(tableRowElement);

                result.add(new KicktippPredictionEntry(
                        teamNamesOfRow.get(0).text(),
                        teamNamesOfRow.get(1).text(),
                        predictedHomeGoals,
                        predictedAwayGoals,
                        spieltippFormsId
                ));
            }
        }
        return result;
    }

    private String getSpieltippFormsIdFromTableRowElement(Element tableRowElement) {
        Pattern pattern = Pattern.compile("\\[(\\d+)]");
        Matcher matcher = pattern.matcher(tableRowElement.select("input").attr("name"));

        if(!matcher.find()) throw new RuntimeException("No spieltippFormsId could be found");
        return matcher.group(1);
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
        @ValueMapping(source = "FC Augsburg", target = "AUGSBURG")
        @ValueMapping(source = "1. FC Union Berlin", target = "UNION_BERLIN")
        @ValueMapping(source = "Bayer 04 Leverkusen", target = "LEVERKUSEN")
        @ValueMapping(source = "RB Leipzig", target = "LEIPZIG")
        @ValueMapping(source = "Borussia Dortmund", target = "DORTMUND")
        @ValueMapping(source = "SC Freiburg", target = "FREIBURG")
        @ValueMapping(source = "Bor. Mönchengladbach", target = "GLADBACH")
        @ValueMapping(source = "Werder Bremen", target = "BREMEN")
        @ValueMapping(source = "VfB Stuttgart", target = "STUTTGART")
        @ValueMapping(source = "SC Paderborn 07", target = "PADERBORN")
        @ValueMapping(source = "FC Schalke 04", target = "SCHALKE")
        @ValueMapping(source = "SV Elversberg", target = "ELVERSBERG")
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
            @Nullable Integer awayTeamGoals,
            String spieltippFormsId
    ) {
    }
}
