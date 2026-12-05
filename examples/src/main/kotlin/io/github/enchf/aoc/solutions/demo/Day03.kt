package io.github.enchf.aoc.solutions.demo

import io.github.enchf.aoc.annotation.AdventProblem
import io.github.enchf.aoc.api.PartOneSolver

@AdventProblem(edition = 2099, day = 3)
class Day03 : PartOneSolver {
    override fun solvePartOne(input: String): String =
        input.trimEnd().lineSequence().sumOf { it.toLong() }.toString()
}
