package io.github.enchf.aoc.execution;

import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.input.InputSelection;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProblemExecutionRequestTest {
    @Test
    void copiesSelectedPartsAndInputs() {
        EnumSet<PuzzlePart> parts = EnumSet.of(PuzzlePart.ONE);
        List<InputSelection> inputs = new ArrayList<>(List.of(InputSelection.official()));
        ProblemExecutionRequest request = new ProblemExecutionRequest(
                new ProblemDescriptor(2026, 1, String.class, parts), parts, inputs);

        parts.add(PuzzlePart.TWO);
        inputs.add(InputSelection.sample(1));

        assertEquals(EnumSet.of(PuzzlePart.ONE), request.parts());
        assertEquals(List.of(InputSelection.official()), request.inputs());
        assertThrows(UnsupportedOperationException.class, () -> request.inputs().add(InputSelection.sample(2)));
    }

    @Test
    void requiresAtLeastOnePartAndInput() {
        ProblemDescriptor problem = new ProblemDescriptor(2026, 1, String.class, EnumSet.of(PuzzlePart.ONE));

        assertThrows(IllegalArgumentException.class,
                () -> new ProblemExecutionRequest(problem, EnumSet.noneOf(PuzzlePart.class),
                        List.of(InputSelection.official())));
        assertThrows(IllegalArgumentException.class,
                () -> new ProblemExecutionRequest(problem, EnumSet.of(PuzzlePart.ONE), List.of()));
    }
}
