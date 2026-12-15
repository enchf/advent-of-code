package io.github.enchf.aoc.execution;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProblemIdTest {
    @Test
    void formatsTheEditionAndZeroPaddedDay() {
        assertEquals("2026/01", new ProblemId(2026, 1).displayName());
        assertEquals("2015/25", new ProblemId(2015, 25).displayName());
    }

    @Test
    void validatesEditionAndDayRanges() {
        assertThrows(IllegalArgumentException.class, () -> new ProblemId(2014, 1));
        assertThrows(IllegalArgumentException.class, () -> new ProblemId(2026, 0));
        assertThrows(IllegalArgumentException.class, () -> new ProblemId(2026, 26));
    }
}
