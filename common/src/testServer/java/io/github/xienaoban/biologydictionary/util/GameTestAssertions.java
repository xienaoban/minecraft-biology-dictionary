package io.github.xienaoban.biologydictionary.util;

import net.minecraft.gametest.framework.GameTestAssertException;

/**
 * 1.19.2 has no {@code GameTestHelper#assertTrue}/{@code assertFalse}; they only arrived in 1.20.
 * These throw the same exception the vanilla helpers do, so the tests read the same either way.
 */
public final class GameTestAssertions {
    private GameTestAssertions() {
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }
}
