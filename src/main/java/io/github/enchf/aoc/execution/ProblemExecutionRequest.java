package io.github.enchf.aoc.execution;

import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.input.InputSelection;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/** Contains the resolved settings for executing one discovered problem. */
public record ProblemExecutionRequest(
        ProblemDescriptor problem,
        Set<PuzzlePart> parts,
        List<InputSelection> inputs
) {
    /** Creates a request with immutable copies of its selected parts and inputs. */
    public ProblemExecutionRequest {
        Objects.requireNonNull(problem, "problem must not be null");
        Objects.requireNonNull(parts, "parts must not be null");
        Objects.requireNonNull(inputs, "inputs must not be null");
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("At least one part must be selected");
        }
        if (inputs.isEmpty()) {
            throw new IllegalArgumentException("At least one input must be selected");
        }
        parts = Set.copyOf(parts);
        inputs = List.copyOf(inputs);
    }
}
