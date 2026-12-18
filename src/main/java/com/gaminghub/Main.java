package com.gaminghub;

import com.gaminghub.server.GameHttpServer;

public class Main {
    public static void main(String[] args) {

        int port = 8081;

        GameHttpServer server = new GameHttpServer(port);

        try {
            server.start();

            System.out.println("----------------------------------");
            System.out.println(" Number Guessing Game Started!");
            System.out.println("----------------------------------");
            System.out.println(
                "Open browser: http://localhost:" + port
            );

        } catch (Exception e) {
            System.err.println("Failed to start application: "
                    + e.getMessage());
        }
    }
    
}
