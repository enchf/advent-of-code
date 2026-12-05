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
 * @param language source language of the implementation
 */
public record ProblemDescriptor(
        int edition,
        int day,
        Class<?> solverClass,
        Set<PuzzlePart> parts,
        SolverLanguage language
) {
    /** Creates a descriptor for a solver with unspecified language. */
    public ProblemDescriptor(int edition, int day, Class<?> solverClass, Set<PuzzlePart> parts) {
        this(edition, day, solverClass, parts, SolverLanguage.OTHER);
    }

    /** Creates a descriptor and defensively copies its supported parts. */
    public ProblemDescriptor {
        Objects.requireNonNull(solverClass, "solverClass must not be null");
        Objects.requireNonNull(language, "language must not be null");
        Objects.requireNonNull(parts, "parts must not be null");
        if (parts.isEmpty()) {
            throw new IllegalArgumentException("A solver must support at least one puzzle part");
        }
        parts = Set.copyOf(parts);
    }
}
