package io.github.enchf.aoc.api;

/**
 * Defines a solver for part two of an Advent of Code puzzle.
 *
 * <p>Implementations may also implement {@link PartOneSolver} when they solve
 * both parts of the same puzzle. Part two receives the puzzle input, not the
 * answer or intermediate state produced by part one.
 */
public interface PartTwoSolver {
    /**
     * Solves part two using the complete puzzle input.
     *
     * @param input the complete puzzle input as provided by the input source
     * @return the answer represented as a string
     */
    String solvePartTwo(String input);
}
