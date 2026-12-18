
package com.gaminghub.service;

import com.gaminghub.model.GameResult;

import java.util.concurrent.ThreadLocalRandom;

public class GameService {

    private int targetNumber;
    private int attempts;
    private boolean gameOver;

    public GameService() {
        startNewGame();
    }

    public synchronized GameResult guess(int number) {

        if (gameOver) {
            return new GameResult(
                    "Game over! Start a new game.",
                    attempts,
                    false,
                    true
            );
        }

        if (number < 1 || number > 100) {
            throw new IllegalArgumentException(
                    "Enter a number between 1 and 100."
            );
        }

        attempts++;

        if (number == targetNumber) {
            gameOver = true;

            return new GameResult(
                    "Congratulations! You guessed correctly!",
                    attempts,
                    true,
                    true
            );
        }

        if (attempts == 10) {
            gameOver = true;

            return new GameResult(
                    "Game over! You have used all 10 attempts.",
                    attempts,
                    false,
                    true
            );
        }

        if (number < targetNumber) {
            return new GameResult(
                    "Too Low! Try a higher number.",
                    attempts,
                    false,
                    false
            );
        }

        return new GameResult(
                "Too High! Try a lower number.",
                attempts,
                false,
                false
        );
    }

    public synchronized void startNewGame() {

        targetNumber = ThreadLocalRandom.current()
                .nextInt(1, 101);

        attempts = 0;
        gameOver = false;
    }

    public synchronized int getAttempts() {
        return attempts;
    }
}
