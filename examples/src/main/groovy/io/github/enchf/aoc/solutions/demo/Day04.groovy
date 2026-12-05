package io.github.enchf.aoc.solutions.demo

import groovy.transform.CompileStatic
import io.github.enchf.aoc.annotation.AdventProblem
import io.github.enchf.aoc.api.PartOneSolver

@CompileStatic
@AdventProblem(edition = 2099, day = 4)
class Day04 implements PartOneSolver {
    @Override
    String solvePartOne(String input) {
        input.readLines().sum(0L) { it.toLong() }.toString()
    }
}
