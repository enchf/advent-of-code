package io.github.enchf.aoc.input;

import io.github.enchf.aoc.discovery.ProblemDescriptor;

import java.util.List;

/** Loads one or more inputs for a discovered puzzle. */
public interface InputLoader {
    /**
     * Resolves an input selection for the given puzzle.
     *
     * @param problem puzzle whose input is requested
     * @param selection selection to resolve
     * @return resolved inputs; selections that expand to many inputs return them in stable order
     * @throws InputLoadException if the selection cannot be resolved or read
     */
    List<PuzzleInput> load(ProblemDescriptor problem, InputSelection selection);
}
