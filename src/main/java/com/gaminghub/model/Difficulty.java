package com.gaminghub.model;

import java.util.Locale;

public enum Difficulty {

    EASY(1, 50),
    MEDIUM(1, 100),
    HARD(1, 200);

    private final int min;
    private final int max;

    Difficulty(int min, int max) {
        this.min = min;
        this.max = max;
    }

    public int min() {
        return min;
    }

    public int max() {
        return max;
    }

    /**
     * Parses a difficulty name case-insensitively.
     *
     * @throws IllegalArgumentException if the value is null, empty or unknown
     */
    public static Difficulty parse(String value) {

        if (value != null) {
            for (Difficulty difficulty : values()) {
                if (difficulty.name().equals(
                        value.toUpperCase(Locale.ROOT))) {
                    return difficulty;
                }
            }
        }

        throw new IllegalArgumentException(
                "Invalid difficulty. Use easy, medium or hard."
        );
    }
}
