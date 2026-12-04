package example.failing;

import io.github.enchf.aoc.annotation.AdventProblem;
import io.github.enchf.aoc.api.PartOneSolver;

@AdventProblem(edition = 2025, day = 1)
public class FailingDay implements PartOneSolver {
    public String solvePartOne(String input) {
        throw new IllegalStateException("solver failed");
    }
}
