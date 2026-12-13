package io.github.enchf.aoc.execution;

import io.github.enchf.aoc.annotation.AdventProblem;
import io.github.enchf.aoc.api.PartOneSolver;
import io.github.enchf.aoc.api.PartTwoSolver;
import io.github.enchf.aoc.discovery.DiscoveryOutcome;
import io.github.enchf.aoc.fixture.ClassGraphProblemFixture;
import io.github.enchf.aoc.discovery.ProblemDiscovery;
import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.input.InputKind;
import io.github.enchf.aoc.input.InputLoadException;
import io.github.enchf.aoc.input.InputSelection;
import io.github.enchf.aoc.input.PuzzleInput;
import io.github.enchf.aoc.result.ExecutionStatus;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProblemRunnerTest {
    @Test
    void runsSelectedPartsWithFreshInstancesAndNotifiesListener() {
        ProblemRunner runner = runner(IndependentParts.class);
        AtomicInteger partEvents = new AtomicInteger();
        AtomicInteger problemEvents = new AtomicInteger();
        RunListener listener = new RunListener() {
            @Override
            public void onPartFinished(io.github.enchf.aoc.discovery.ProblemDescriptor problem,
                                       PuzzleInput input,
                                       io.github.enchf.aoc.result.PartExecutionResult result) {
                partEvents.incrementAndGet();
            }

            @Override
            public void onProblemFinished(io.github.enchf.aoc.result.ProblemExecutionResult result) {
                problemEvents.incrementAndGet();
            }
        };

        RunPlan plan = planFor(2025, 10, PuzzlePart.ONE, PuzzlePart.TWO);
        var report = runner.run(plan, listener);

        assertEquals(List.of("1", "1"), report.results().get(0).parts().stream()
                .map(part -> part.answer()).toList());
        assertEquals(2, partEvents.get());
        assertEquals(1, problemEvents.get());
        assertTrue(report.issues().isEmpty());
    }

    @Test
    void recordsSolverExceptionsAsFailedPartResultsAndContinues() {
        ProblemRunner runner = runner(OnePartThrows.class);
        var report = runner.run(planFor(2025, 11, PuzzlePart.ONE, PuzzlePart.TWO));

        assertEquals(2, report.results().get(0).parts().size());
        assertEquals(ExecutionStatus.FAILED, report.results().get(0).parts().get(0).status());
        assertEquals(ExecutionStatus.SUCCEEDED, report.results().get(0).parts().get(1).status());
    }

    @Test
    void recordsSolverErrorsAsFailedPartResultsAndContinues() {
        ProblemRunner runner = runner(NotImplementedYet.class, IndependentParts.class);
        RunPlan plan = RunPlan.builder()
                .includeEdition(EditionPlan.builder().year(2025).input(InputSelection.custom("inline", "x")).build())
                .build();

        var report = runner.run(plan);

        assertEquals(2, report.results().size());
        var failed = report.results().get(1).parts().get(0);
        assertEquals(ExecutionStatus.FAILED, failed.status());
        assertEquals("not implemented", failed.error().getMessage());
        assertEquals(ExecutionStatus.SUCCEEDED, report.results().get(0).parts().get(0).status());
    }

    @Test
    void reportsUnsupportedRequestedParts() {
        ProblemRunner runner = runner(ClassGraphProblemFixture.class);
        var report = runner.run(planFor(2025, 1, PuzzlePart.TWO));

        assertEquals(ExecutionStatus.FAILED, report.results().get(0).parts().get(0).status());
    }

    @Test
    void recordsInputFailuresAndContinuesWithOtherSelections() {
        ProblemRunner runner = new ProblemRunner(discovery(IndependentParts.class), (problem, selection) -> {
            if (selection instanceof InputSelection.Sample) {
                throw new InputLoadException("sample missing");
            }
            return List.of(new PuzzleInput(InputKind.CUSTOM, "inline", "x"));
        });
        RunPlan plan = RunPlan.builder()
                .includeProblem(ProblemPlan.builder().edition(2025).day(10)
                        .part(PuzzlePart.ONE)
                        .input(InputSelection.sample(1))
                        .input(InputSelection.custom("inline", "x"))
                        .build())
                .build();

        var report = runner.run(plan);

        assertEquals(1, report.results().size());
        assertEquals(1, report.issues().size());
        assertEquals("sample missing", report.issues().get(0).message());
    }

    @Test
    void reportsMissingProblemSelection() {
        ProblemRunner runner = runner(IndependentParts.class);
        RunPlan plan = RunPlan.builder()
                .includeProblem(ProblemPlan.builder().edition(2025).day(12).build())
                .build();

        var report = runner.run(plan);

        assertTrue(report.results().isEmpty());
        assertEquals("The requested problem was not found", report.issues().get(0).message());
    }

    private static ProblemRunner runner(Class<?>... solvers) {
        return new ProblemRunner(discovery(solvers),
                (problem, selection) -> List.of(new PuzzleInput(InputKind.CUSTOM, "inline", "x")));
    }

    private static ProblemDiscovery discovery(Class<?>... solvers) {
        return ProblemDiscovery.builder()
                .packageName("io.github.enchf.aoc.execution")
                .strategy(packages -> new DiscoveryOutcome<>(List.of(solvers), List.of()))
                .build();
    }

    private static RunPlan planFor(int year, int day, PuzzlePart... parts) {
        ProblemPlan.ProblemPlanBuilder builder = ProblemPlan.builder().edition(year).day(day)
                .input(InputSelection.custom("inline", "x"));
        for (PuzzlePart part : parts) {
            builder.part(part);
        }
        return RunPlan.builder().includeProblem(builder.build()).build();
    }

    @AdventProblem(edition = 2025, day = 10)
    public static class IndependentParts implements PartOneSolver, PartTwoSolver {
        private int calls;
        public IndependentParts() { }
        public String solvePartOne(String input) { return String.valueOf(++calls); }
        public String solvePartTwo(String input) { return String.valueOf(++calls); }
    }

    @AdventProblem(edition = 2025, day = 11)
    public static class OnePartThrows implements PartOneSolver, PartTwoSolver {
        public OnePartThrows() { }
        public String solvePartOne(String input) { throw new IllegalArgumentException("bad input"); }
        public String solvePartTwo(String input) { return "ok"; }
    }

    @AdventProblem(edition = 2025, day = 12)
    public static class NotImplementedYet implements PartOneSolver {
        public NotImplementedYet() { }
        // Kotlin's TODO() and Scala's ??? throw Error subclasses.
        public String solvePartOne(String input) { throw new Error("not implemented"); }
    }
}
