
package com.gaminghub.controller;

import com.gaminghub.model.Difficulty;
import com.gaminghub.model.GameResult;
import com.gaminghub.service.GameService;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class GameController implements HttpHandler {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {

            if ("POST".equalsIgnoreCase(method)
                    && "/api/guess".equals(path)) {

                handleGuess(exchange);

            } else if ("POST".equalsIgnoreCase(method)
                    && "/api/new-game".equals(path)) {

                handleNewGame(exchange);

            } else {

                sendResponse(exchange, 405,
                        "{\"message\":\"Method not allowed\"}");
            }

        } catch (IllegalArgumentException e) {

            sendResponse(exchange, 400,
                    "{\"message\":\"" + e.getMessage() + "\"}");

        } catch (Exception e) {

            e.printStackTrace();

            sendResponse(exchange, 500,
                    "{\"message\":\"Internal server error\"}");
        }
    }

    private void handleGuess(HttpExchange exchange)
            throws IOException {

        String body = new String(
                exchange.getRequestBody().readAllBytes(),
                StandardCharsets.UTF_8
        ).trim();

        int number;

        try {
            number = Integer.parseInt(body);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Please enter a valid number."
            );
        }

        GameResult result = gameService.guess(number);

        String json = String.format(
                "{\"message\":\"%s\",\"attempts\":%d,"
                        + "\"correct\":%b,\"gameOver\":%b}",
                result.message(),
                result.attempts(),
                result.correct(),
                result.gameOver()
        );

        sendResponse(exchange, 200, json);
    }

    private void handleNewGame(HttpExchange exchange)
            throws IOException {

        // Validate before touching game state so an invalid
        // difficulty never resets the current game.
        Difficulty difficulty = parseDifficulty(
                exchange.getRequestURI().getRawQuery()
        );

        gameService.startNewGame(difficulty);

        sendResponse(exchange, 200,
                "{\"message\":\"New game started!\","
                        + "\"attempts\":0}");
    }

    /**
     * Missing "difficulty" parameter defaults to MEDIUM. A present but
     * empty or unknown value is rejected.
     */
    private Difficulty parseDifficulty(String rawQuery) {

        if (rawQuery == null) {
            return Difficulty.MEDIUM;
        }

        for (String pair : rawQuery.split("&")) {

            int separator = pair.indexOf('=');
            String key = separator < 0 ? pair : pair.substring(0, separator);

            if ("difficulty".equals(key)) {
                String value = separator < 0
                        ? ""
                        : URLDecoder.decode(
                                pair.substring(separator + 1),
                                StandardCharsets.UTF_8);

                return Difficulty.parse(value);
            }
        }

        return Difficulty.MEDIUM;
    }

    private void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response
    ) throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(statusCode, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
