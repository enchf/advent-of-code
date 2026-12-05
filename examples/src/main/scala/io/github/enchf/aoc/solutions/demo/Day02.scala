package io.github.enchf.aoc.solutions.demo

import io.github.enchf.aoc.annotation.AdventProblem
import io.github.enchf.aoc.api.PartOneSolver

@AdventProblem(edition = 2099, day = 2)
class Day02 extends PartOneSolver:
  override def solvePartOne(input: String): String =
    input.linesIterator.map(_.toLong).sum.toString
