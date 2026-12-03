package io.github.enchf.aoc.result;

import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.enchf.aoc.input.PuzzleInput;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/** Stores the part outcomes for one problem executed with one resolved input. */
public record ProblemExecutionResult(
        ProblemDescriptor problem,
        PuzzleInput input,
        List<PartExecutionResult> parts,
        Duration duration
) {
    /** Creates a problem execution result with an immutable list of part outcomes. */
    public ProblemExecutionResult {
        Objects.requireNonNull(problem, "problem must not be null");
        Objects.requireNonNull(input, "input must not be null");
        Objects.requireNonNull(parts, "parts must not be null");
        Objects.requireNonNull(duration, "duration must not be null");
        parts = List.copyOf(parts);
        if (duration.isNegative()) {
            throw new IllegalArgumentException("duration must not be negative");
        }
    }
}
