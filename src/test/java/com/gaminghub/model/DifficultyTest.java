package com.gaminghub.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DifficultyTest {

    @Test
    void shouldMapDifficultiesToRanges() {
        assertEquals(1, Difficulty.EASY.min());
        assertEquals(50, Difficulty.EASY.max());
        assertEquals(1, Difficulty.MEDIUM.min());
        assertEquals(100, Difficulty.MEDIUM.max());
        assertEquals(1, Difficulty.HARD.min());
        assertEquals(200, Difficulty.HARD.max());
    }

    @ParameterizedTest
    @ValueSource(strings = {"hard", "HARD", "HaRd", "Hard"})
    void shouldParseCaseInsensitively(String value) {
        assertEquals(Difficulty.HARD, Difficulty.parse(value));
    }

    @Test
    void shouldParseEachDifficultyName() {
        assertEquals(Difficulty.EASY, Difficulty.parse("easy"));
        assertEquals(Difficulty.MEDIUM, Difficulty.parse("Medium"));
        assertEquals(Difficulty.HARD, Difficulty.parse("hard"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"INVALID", " ", " hard", "extreme"})
    void shouldRejectNullEmptyOrUnknownValues(String value) {
        assertThrows(
                IllegalArgumentException.class,
                () -> Difficulty.parse(value)
        );
    }
}
