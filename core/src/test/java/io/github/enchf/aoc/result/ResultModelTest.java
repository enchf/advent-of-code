package io.github.enchf.aoc.result;

import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.discovery.DiscoveryReport;
import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.enchf.aoc.input.InputKind;
import io.github.enchf.aoc.input.PuzzleInput;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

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

    @Test
    void problemExecutionResultCopiesPartsAndRejectsNegativeDuration() {
        ProblemDescriptor problem = new ProblemDescriptor(2026, 1, String.class, EnumSet.of(PuzzlePart.ONE));
        PuzzleInput input = new PuzzleInput(InputKind.OFFICIAL, "official", "data");
        List<PartExecutionResult> parts = new ArrayList<>(List.of(
                PartExecutionResult.succeeded(PuzzlePart.ONE, "42", Duration.ZERO)));
        ProblemExecutionResult result = new ProblemExecutionResult(problem, input, parts, Duration.ZERO);

        parts.clear();

        assertEquals(1, result.parts().size());
        assertThrows(UnsupportedOperationException.class,
                () -> result.parts().add(PartExecutionResult.succeeded(PuzzlePart.TWO, "", Duration.ZERO)));
        assertThrows(IllegalArgumentException.class,
                () -> new ProblemExecutionResult(problem, input, List.of(), Duration.ofNanos(-1)));
    }

    @Test
    void runReportCopiesCollectionsAndRejectsNegativeDuration() {
        List<ProblemExecutionResult> results = new ArrayList<>();
        DiscoveryReport discovery = new DiscoveryReport(List.of(), List.of());
        RunReport report = new RunReport(discovery, results, List.of(), Duration.ZERO);

        results.add(null);

        assertEquals(List.of(), report.results());
        assertThrows(UnsupportedOperationException.class, () -> report.results().add(null));
        assertThrows(IllegalArgumentException.class,
                () -> new RunReport(discovery, List.of(), List.of(), Duration.ofNanos(-1)));
    }
}
