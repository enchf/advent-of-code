package example.puzzles;

import io.github.enchf.aoc.annotation.AdventProblem;
import io.github.enchf.aoc.api.PartOneSolver;
import io.github.enchf.aoc.api.PartTwoSolver;

@AdventProblem(edition = 2025, day = 1)
public class Day01 implements PartOneSolver, PartTwoSolver {
    public String solvePartOne(String input) {
        return "one-" + input.strip();
    }

    public String solvePartTwo(String input) {
        return "two-" + input.strip();
    }
}
