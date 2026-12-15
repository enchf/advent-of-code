package io.github.enchf.aoc.input;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class InputLoadExceptionTest {
    @Test
    void supportsMessageOnlyAndCausedExceptions() {
        assertEquals("missing input", new InputLoadException("missing input").getMessage());

        IllegalStateException cause = new IllegalStateException("unavailable");
        InputLoadException exception = new InputLoadException("failed to load", cause);

        assertEquals("failed to load", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
