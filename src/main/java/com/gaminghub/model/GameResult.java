package com.gaminghub.model;

public record GameResult(
        String message,
        int attempts,
        boolean correct,
        boolean gameOver
) {
}
