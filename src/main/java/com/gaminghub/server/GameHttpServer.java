package com.gaminghub.server;

import com.gaminghub.controller.GameController;
import com.gaminghub.service.GameService;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GameHttpServer {

    private final int port;
    private HttpServer server;
    private ExecutorService executor;

    public GameHttpServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {

        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", port),
                0
        );

        GameService gameService = new GameService();

        server.createContext(
                "/api/",
                new GameController(gameService)
        );

        server.createContext("/", this::serveStaticFiles);

        executor = Executors.newFixedThreadPool(5);
        server.setExecutor(executor);

        server.start();
    }

    public void stop() {

        if (server != null) {
            server.stop(0);
        }

        if (executor != null) {
            executor.shutdownNow();
        }
    }

    private void serveStaticFiles(HttpExchange exchange)
            throws IOException {

        String requestPath = exchange.getRequestURI().getPath();

        String resourcePath;

        if ("/".equals(requestPath)) {
            resourcePath = "/static/index.html";
        } else {
            resourcePath = "/static" + requestPath;
        }

        // Only serve the expected frontend resources.
        String normalized = Path.of(resourcePath)
                .normalize()
                .toString()
                .replace('\\', '/');

        if (!normalized.startsWith("/static/")
                || normalized.contains("..")) {

            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }

        try (InputStream input = getClass()
                .getResourceAsStream(normalized)) {

            if (input == null) {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
                return;
            }

            byte[] content = input.readAllBytes();

            String contentType = getContentType(normalized);

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    contentType
            );

            exchange.getResponseHeaders().set(
                    "Cache-Control",
                    "no-cache"
            );

            exchange.sendResponseHeaders(200, content.length);

            try (var output = exchange.getResponseBody()) {
                output.write(content);
            }
        }
    }

    private String getContentType(String path) {

        if (path.endsWith(".html")) {
            return "text/html; charset=UTF-8";
        }

        if (path.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }

        if (path.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }

        return "application/octet-stream";
    }
}
