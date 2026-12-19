package com.gaminghub.controller;

import com.gaminghub.service.GameService;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises the real GameController over HTTP on an ephemeral port. */
class GameControllerApiTest {

    private static final String NEW_GAME_BODY =
            "{\"message\":\"New game started!\",\"attempts\":0}";

    private HttpServer server;
    private GameService gameService;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void setUp() throws IOException {
        gameService = new GameService();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/", new GameController(gameService));
        server.start();
        baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void newGameWithoutDifficultyDefaultsToMediumAndKeepsResponseShape()
            throws Exception {
        HttpResponse<String> response = post("/api/new-game", "");

        assertEquals(200, response.statusCode());
        assertEquals(NEW_GAME_BODY, response.body());
        assertEquals(100, gameService.getMaxNumber());
        assertEquals(400, post("/api/guess", "101").statusCode());
    }

    @Test
    void newGameAcceptsDifficultyCaseInsensitively() throws Exception {
        HttpResponse<String> response =
                post("/api/new-game?difficulty=HaRd", "");

        assertEquals(200, response.statusCode());
        assertEquals(NEW_GAME_BODY, response.body());
        assertEquals(1, gameService.getMinNumber());
        assertEquals(200, gameService.getMaxNumber());
        assertEquals(200, post("/api/guess", "150").statusCode());
    }

    @Test
    void newGameAppliesEasyRange() throws Exception {
        assertEquals(200,
                post("/api/new-game?difficulty=easy", "").statusCode());

        assertEquals(50, gameService.getMaxNumber());
    }

    @Test
    void outOfRangeGuessReturns400AndDoesNotConsumeAttempt()
            throws Exception {
        post("/api/new-game?difficulty=easy", "");

        HttpResponse<String> rejected = post("/api/guess", "60");

        assertEquals(400, rejected.statusCode());
        assertEquals(0, gameService.getAttempts());

        HttpResponse<String> accepted = post("/api/guess", "25");

        assertEquals(200, accepted.statusCode());
        assertEquals(1, attemptsIn(accepted.body()));
    }

    @Test
    void invalidDifficultyReturns400AndDoesNotResetGame() throws Exception {
        post("/api/new-game?difficulty=hard", "");
        setTarget(150);
        post("/api/guess", "10");
        assertEquals(1, gameService.getAttempts());

        HttpResponse<String> response =
                post("/api/new-game?difficulty=INVALID", "");

        assertEquals(400, response.statusCode());
        assertEquals(1, gameService.getAttempts());
        assertEquals(200, gameService.getMaxNumber());
        assertEquals(150, targetOf());
        assertEquals(2, attemptsIn(post("/api/guess", "20").body()));
    }

    @Test
    void emptyDifficultyReturns400AndDoesNotResetGame() throws Exception {
        setTarget(70);
        post("/api/guess", "10");

        assertEquals(400,
                post("/api/new-game?difficulty=", "").statusCode());
        assertEquals(400,
                post("/api/new-game?difficulty", "").statusCode());

        assertEquals(1, gameService.getAttempts());
        assertEquals(70, targetOf());
    }

    @Test
    void invalidDifficultyErrorDoesNotEchoInput() throws Exception {
        HttpResponse<String> response =
                post("/api/new-game?difficulty=%22%3Cx%3E", "");

        assertEquals(400, response.statusCode());
        assertFalse(response.body().contains("<x>"));
    }

    @Test
    void otherQueryParametersAreIgnored() throws Exception {
        assertEquals(200, post("/api/new-game?foo=bar", "").statusCode());
        assertEquals(100, gameService.getMaxNumber());
    }

    private HttpResponse<String> post(String path, String body)
            throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static int attemptsIn(String json) {
        Matcher matcher = Pattern.compile("\"attempts\":([0-9]+)").matcher(json);
        assertTrue(matcher.find(), json);
        return Integer.parseInt(matcher.group(1));
    }

    private void setTarget(int value) {
        try {
            Field field = GameService.class.getDeclaredField("targetNumber");
            field.setAccessible(true);
            field.setInt(gameService, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private int targetOf() {
        try {
            Field field = GameService.class.getDeclaredField("targetNumber");
            field.setAccessible(true);
            return field.getInt(gameService);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
