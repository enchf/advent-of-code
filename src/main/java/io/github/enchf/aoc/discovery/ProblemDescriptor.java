package io.github.enchf.aoc.discovery;

import java.util.Objects;
import java.util.Set;

/**
 * Describes a discovered Advent of Code puzzle solver and the parts it supports.
 *
 * @param edition the Advent of Code edition year
 * @param day the puzzle day, from 1 to 25
 * @param solverClass the concrete class that implements the solver
 * @param parts the puzzle parts implemented by the solver
 */
public record ProblemDescriptor(
        int edition,
        int day,
        Class<?> solverClass,
        Set<PuzzlePart> parts
) {
    /** Creates a descriptor and defensively copies its supported parts. */
    public ProblemDescriptor {
        Objects.requireNonNull(solverClass, "solverClass must not be null");
        Objects.requireNonNull(parts, "parts must not be null");
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("A solver must support at least one puzzle part");
        }
        parts = Set.copyOf(parts);
    }
}
