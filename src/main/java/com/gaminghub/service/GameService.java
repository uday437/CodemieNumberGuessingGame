
package com.gaminghub.service;

import com.gaminghub.model.Difficulty;
import com.gaminghub.model.GameResult;

import java.util.concurrent.ThreadLocalRandom;

public class GameService {

    private int targetNumber;
    private int attempts;
    private boolean gameOver;
    private int minNumber;
    private int maxNumber;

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

        if (number < minNumber || number > maxNumber) {
            throw new IllegalArgumentException(
                    "Enter a number between " + minNumber
                            + " and " + maxNumber + "."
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
        startNewGame(Difficulty.MEDIUM);
    }

    public synchronized void startNewGame(Difficulty difficulty) {

        minNumber = difficulty.min();
        maxNumber = difficulty.max();

        targetNumber = ThreadLocalRandom.current()
                .nextInt(minNumber, maxNumber + 1);

        attempts = 0;
        gameOver = false;
    }

    public synchronized int getAttempts() {
        return attempts;
    }

    public synchronized int getMinNumber() {
        return minNumber;
    }

    public synchronized int getMaxNumber() {
        return maxNumber;
    }
}
