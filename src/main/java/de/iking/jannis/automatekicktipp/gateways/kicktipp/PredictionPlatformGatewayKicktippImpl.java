package de.iking.jannis.automatekicktipp.gateways.kicktipp;

import de.iking.jannis.automatekicktipp.entities.*;
import de.iking.jannis.automatekicktipp.usecases.PredictMatchdaysForPredictionPlatformUserUseCase;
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
import org.mapstruct.Mapper;
import org.mapstruct.ValueMapping;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
@RequiredArgsConstructor
public class PredictionPlatformGatewayKicktippImpl implements PredictMatchdaysForPredictionPlatformUserUseCase.PredictionPlatformGateway {

    private final FootballTeamMapper footballTeamMapper;

    @Override
    public void placePredictionsOnPlatform(List<MatchPrediction> matchPredictions) {
        log.info("Place predictions on kicktipp!");
    }

    @Override
    public List<Match> getUnpredictedMatchesOfUpcomingMatchday(PredictionPlatformUser predictionPlatformUser, PredictionLeague predictionLeague) {
        BasicCookieStore basicCookieStore = new BasicCookieStore();

        try (CloseableHttpClient closeableHttpClient = HttpClients.custom().setDefaultCookieStore(basicCookieStore).build()) {
            // LOGIN
            ClassicHttpRequest postLoginHttpRequest = ClassicRequestBuilder.post("https://www.kicktipp.de/info/profil/loginaction")
                    .setEntity(new UrlEncodedFormEntity(Arrays.asList(
                            new BasicNameValuePair("kennung", predictionPlatformUser.username()),
                            new BasicNameValuePair("passwort", predictionPlatformUser.password()))))
                    .build();

            closeableHttpClient.execute(postLoginHttpRequest, response -> {
                System.out.println(response.getCode() + " " + response.getReasonPhrase());
                return null;
            });

            // GETTING MATCHES

            ClassicHttpRequest getMatchesOfCurrentMatchdayHttpRequest = ClassicRequestBuilder.get("https://www.kicktipp.de/matellia-maschinen/tippabgabe")
                    .build();

            return closeableHttpClient.execute(getMatchesOfCurrentMatchdayHttpRequest, response -> {
                System.out.println(response.getCode() + " " + response.getReasonPhrase());
                HttpEntity responseEntity = response.getEntity();
                InputStream responseContentStream = responseEntity.getContent();
                InputStreamReader inputStreamReader = new InputStreamReader(responseContentStream);
                try (BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {
                    return bufferedReader.lines()
                            .flatMap(line -> this.getAllTableRowsOutOfHtmlLine(line).stream())
                            .map(row -> this.createMatchOutOfTableRowIfNotAlreadyPredicted(row, predictionLeague.footballLeague(), predictionLeague.season()))
                            .toList();
                }
            });

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private List<String> getAllTableRowsOutOfHtmlLine(String htmlLine) {
        Pattern pattern = Pattern.compile("<tr>(.*?)</tr>", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(htmlLine);
        ArrayList<String> result = new ArrayList<>();

        while (matcher.find()) {
            String rowContent = matcher.group(1);
            result.add(rowContent);
        }

        return result;
    }

    private Match createMatchOutOfTableRowIfNotAlreadyPredicted(String tableRow, FootballLeague footballLeague, Season season) {
        String regex =
                "<td class=\"nw\">(.*?)</td>\\s*" +
                        "<td class=\"nw\">(.*?)</td>.*?" +
                        "heimTipp\"[^>]*value=\"(\\d*)\".*?" +
                        "gastTipp\"[^>]*value=\"(\\d*)\"";         // Gast-Tore
        Pattern pattern = Pattern.compile(regex, Pattern.DOTALL);
        Matcher matcher = pattern.matcher(tableRow);

        if (!matcher.find()) return null;

        String homeTeam = matcher.group(1);
        String awayTeam = matcher.group(2);
        String homeGoals = matcher.group(3);
        String awayGoals = matcher.group(4);

        if (!homeGoals.isBlank() && !awayGoals.isBlank()) return null; // Already predicted

        return new Match(
                footballLeague,
                season,
                0, // TODO: HIER MATCHDAY NOCH EINFUEGEN
                footballTeamMapper.mapStringToFootballTeam(homeTeam),
                footballTeamMapper.mapStringToFootballTeam(awayTeam)
        );

    }

    @Mapper
    abstract static class FootballTeamMapper {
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
        abstract FootballTeam mapStringToFootballTeam(String teamName);
    }
}
