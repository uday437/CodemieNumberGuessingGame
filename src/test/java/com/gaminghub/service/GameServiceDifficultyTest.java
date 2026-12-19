package com.gaminghub.service;

import com.gaminghub.model.Difficulty;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class GameServiceDifficultyTest {

    @Test
    void shouldDefaultToMediumRange() {
        GameService service = new GameService();

        assertEquals(1, service.getMinNumber());
        assertEquals(100, service.getMaxNumber());
    }

    @Test
    void shouldStoreActiveRangeForEachDifficulty() {
        GameService service = new GameService();

        for (Difficulty difficulty : Difficulty.values()) {
            service.startNewGame(difficulty);

            assertEquals(difficulty.min(), service.getMinNumber());
            assertEquals(difficulty.max(), service.getMaxNumber());
        }
    }

    @Test
    void shouldGenerateTargetWithinDifficultyRange() {
        GameService service = new GameService();

        for (Difficulty difficulty : Difficulty.values()) {
            for (int i = 0; i < 500; i++) {
                service.startNewGame(difficulty);

                int target = targetOf(service);
                assertTrue(target >= difficulty.min()
                        && target <= difficulty.max());
            }
        }
    }

    @Test
    void shouldRejectOutOfRangeGuessWithoutConsumingAttempt() {
        GameService service = new GameService();
        service.startNewGame(Difficulty.EASY);

        assertThrows(IllegalArgumentException.class,
                () -> service.guess(60));
        assertThrows(IllegalArgumentException.class,
                () -> service.guess(0));

        assertEquals(0, service.getAttempts());
    }

    @Test
    void shouldAcceptBoundaryGuessesForHard() {
        GameService service = new GameService();
        service.startNewGame(Difficulty.HARD);
        setTarget(service, 100);

        assertDoesNotThrow(() -> service.guess(1));
        assertDoesNotThrow(() -> service.guess(200));
        assertThrows(IllegalArgumentException.class,
                () -> service.guess(201));
        assertEquals(2, service.getAttempts());
    }

    @Test
    void shouldResetAttemptsWhenNewGameStartsWithDifficulty() {
        GameService service = new GameService();
        service.guess(50);

        service.startNewGame(Difficulty.HARD);

        assertEquals(0, service.getAttempts());
    }

    @Test
    void shouldKeepTenAttemptLimitForAllDifficulties() {
        for (Difficulty difficulty : Difficulty.values()) {
            GameService service = new GameService();
            service.startNewGame(difficulty);
            setTarget(service, difficulty.max());

            for (int i = 0; i < 9; i++) {
                assertFalse(service.guess(1).gameOver());
            }

            assertTrue(service.guess(1).gameOver());
            assertEquals(10, service.getAttempts());
        }
    }

    private static int targetOf(GameService service) {
        try {
            Field field = GameService.class.getDeclaredField("targetNumber");
            field.setAccessible(true);
            return field.getInt(service);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static void setTarget(GameService service, int value) {
        try {
            Field field = GameService.class.getDeclaredField("targetNumber");
            field.setAccessible(true);
            field.setInt(service, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }
}
