package io.github.enchf.aoc.result;

import io.github.enchf.aoc.discovery.PuzzlePart;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ResultModelTest {
    @Test
    void enforcesSuccessfulAndFailedPartResultShapes() {
        assertEquals(ExecutionStatus.SUCCEEDED,
                PartExecutionResult.succeeded(PuzzlePart.ONE, "42", Duration.ZERO).status());
        assertEquals(ExecutionStatus.FAILED,
                PartExecutionResult.failed(PuzzlePart.TWO, Duration.ZERO, new RuntimeException()).status());
        assertThrows(IllegalArgumentException.class,
                () -> new PartExecutionResult(PuzzlePart.ONE, ExecutionStatus.SUCCEEDED, null, Duration.ZERO, null));
        assertThrows(IllegalArgumentException.class,
                () -> new PartExecutionResult(PuzzlePart.ONE, ExecutionStatus.FAILED, null, Duration.ZERO, null));
        assertThrows(IllegalArgumentException.class,
                () -> PartExecutionResult.succeeded(PuzzlePart.ONE, "42", Duration.ofNanos(-1)));
    }
}
