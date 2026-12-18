package com.gaminghub.ui;

import com.gaminghub.server.GameHttpServer;

import java.io.IOException;
import java.net.ServerSocket;

/** Starts the real application on a free local port for browser tests. */
final class UiTestServer {

    private final GameHttpServer server;
    private final int port;

    private UiTestServer(GameHttpServer server, int port) {
        this.server = server;
        this.port = port;
    }

    static UiTestServer start() throws IOException {
        int port;
        try (ServerSocket socket = new ServerSocket(0)) {
            port = socket.getLocalPort();
        }

        GameHttpServer server = new GameHttpServer(port);
        server.start();
        return new UiTestServer(server, port);
    }

    String url() {
        return "http://127.0.0.1:" + port + "/";
    }

    void stop() {
        server.stop();
    }
}
