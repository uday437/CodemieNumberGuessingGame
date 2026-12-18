
package com.gaminghub.service;

import com.gaminghub.model.GameResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {

    private GameService gameService;

    @BeforeEach
    void setUp() {
        gameService = new GameService();
    }

    @Test
    void shouldStartNewGameWithZeroAttempts() {
        assertEquals(0, gameService.getAttempts());
    }

    @Test
    void shouldRejectNumberBelowRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> gameService.guess(0)
        );
        assertEquals(0, gameService.getAttempts());
    }

    @Test
    void shouldRejectNumberAboveRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> gameService.guess(101)
        );
        assertEquals(0, gameService.getAttempts());
    }

    @Test
    void shouldAcceptMinimumBoundaryNumber() {
        assertDoesNotThrow(() -> gameService.guess(1));
    }

    @Test
    void shouldAcceptMiddleRangeNumber() {
        assertDoesNotThrow(() -> gameService.guess(50));
    }

    @Test
    void shouldAcceptMaximumBoundaryNumber() {
        assertDoesNotThrow(() -> gameService.guess(100));
    }

    @Test
    void shouldIncrementAttemptsAfterGuess() {
        gameService.guess(50);

        assertEquals(1, gameService.getAttempts());
    }

    @Test
    void shouldResetAttemptsWhenNewGameStarts() {
        gameService.guess(50);

        gameService.startNewGame();

        assertEquals(0, gameService.getAttempts());
    }

    @Test
    void shouldReturnGameResultAfterGuess() {

        GameResult result = gameService.guess(50);

        assertNotNull(result);
        assertNotNull(result.message());
        assertEquals(1, result.attempts());
    }

    @Test
    void shouldReturnGameOverForOutOfRangeGuessAfterWinningGame() {

        setTargetNumber(50);

        GameResult winningResult = gameService.guess(50);
        GameResult postGameResult = gameService.guess(101);

        assertTrue(winningResult.correct());
        assertEquals(1, winningResult.attempts());
        assertEquals("Game over! Start a new game.", postGameResult.message());
        assertEquals(1, postGameResult.attempts());
        assertFalse(postGameResult.correct());
        assertTrue(postGameResult.gameOver());
        assertEquals(1, gameService.getAttempts());
    }

    @Test
    void shouldWinOnCorrectGuessAtEachAttemptFromOneThroughNine() {
        for (int winningAttempt = 1; winningAttempt <= 9; winningAttempt++) {
            gameService = new GameService();
            setTargetNumber(100);

            for (int attempt = 1; attempt < winningAttempt; attempt++) {
                gameService.guess(50);
            }

            GameResult result = gameService.guess(100);

            assertTrue(result.correct());
            assertTrue(result.gameOver());
            assertEquals(winningAttempt, result.attempts());
            assertEquals(
                    "Congratulations! You guessed correctly!",
                    result.message()
            );
        }
    }

    @Test
    void shouldWinOnCorrectGuessAtAttemptTen() {
        setTargetNumber(100);
        for (int attempt = 0; attempt < 9; attempt++) {
            gameService.guess(50);
        }

        GameResult result = gameService.guess(100);

        assertTrue(result.correct());
        assertTrue(result.gameOver());
        assertEquals(10, result.attempts());
        assertEquals(
                "Congratulations! You guessed correctly!",
                result.message()
        );
    }

    @Test
    void shouldReturnGameOverForOutOfRangeGuessAfterIncorrectTenthGuess() {
        setTargetNumber(100);
        for (int attempt = 0; attempt < 9; attempt++) {
            gameService.guess(50);
        }

        GameResult lossResult = gameService.guess(50);
        GameResult postGameResult = gameService.guess(0);

        assertFalse(lossResult.correct());
        assertTrue(lossResult.gameOver());
        assertEquals(10, lossResult.attempts());
        assertEquals(
                "Game over! You have used all 10 attempts.",
                lossResult.message()
        );
        assertEquals("Game over! Start a new game.", postGameResult.message());
        assertEquals(10, postGameResult.attempts());
        assertTrue(postGameResult.gameOver());
        assertEquals(10, gameService.getAttempts());
    }

    @Test
    void shouldCountRepeatedValidGuessesIndividually() {
        setTargetNumber(100);

        gameService.guess(50);
        GameResult secondResult = gameService.guess(50);

        assertEquals(2, secondResult.attempts());
        assertEquals(2, gameService.getAttempts());
    }

    @Test
    void shouldResetActiveGameAndAllowAnotherGuess() {
        setTargetNumber(100);
        gameService.guess(50);

        gameService.startNewGame();

        assertEquals(0, gameService.getAttempts());
        assertTargetIsInRange();
        GameResult result = gameService.guess(guessDifferentFromTarget());
        assertFalse(result.gameOver());
        assertEquals(1, result.attempts());
    }

    @Test
    void shouldResetEndedGameAndAllowAnotherGuess() {
        setTargetNumber(50);
        gameService.guess(50);

        gameService.startNewGame();

        assertEquals(0, gameService.getAttempts());
        assertTargetIsInRange();
        GameResult result = gameService.guess(guessDifferentFromTarget());
        assertFalse(result.gameOver());
        assertEquals(1, result.attempts());
    }

    private void setTargetNumber(int targetNumber) {
        try {
            Field field = GameService.class.getDeclaredField("targetNumber");
            field.setAccessible(true);
            field.setInt(gameService, targetNumber);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to set the test target number", e);
        }
    }

    private int getTargetNumber() {
        try {
            Field field = GameService.class.getDeclaredField("targetNumber");
            field.setAccessible(true);
            return field.getInt(gameService);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to read the test target number", e);
        }
    }

    private void assertTargetIsInRange() {
        int targetNumber = getTargetNumber();
        assertTrue(targetNumber >= 1 && targetNumber <= 100);
    }

    private int guessDifferentFromTarget() {
        return getTargetNumber() == 1 ? 2 : 1;
    }
}
