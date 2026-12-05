package io.github.enchf.aoc.solutions.demo;

import io.github.enchf.aoc.annotation.AdventProblem;
import io.github.enchf.aoc.api.PartOneSolver;

@AdventProblem(edition = 2099, day = 1)
public class Day01 implements PartOneSolver {
    @Override
    public String solvePartOne(String input) {
        return Long.toString(input.lines().mapToLong(Long::parseLong).sum());
    }
}
