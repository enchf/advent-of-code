package io.github.enchf.aoc.api;

/**
 * Defines a solver for part one of an Advent of Code puzzle.
 *
 * <p>Implementations may also implement {@link PartTwoSolver} when they solve
 * both parts of the same puzzle.
 */
public interface PartOneSolver {
    /**
     * Solves part one using the complete puzzle input.
     *
     * @param input the complete puzzle input as provided by the input source
     * @return the answer represented as a string
     */
    String solvePartOne(String input);
}
