package io.github.enchf.aoc.execution;

import java.util.List;
import java.util.Objects;

/** Holds executable problem requests and explicit problems that were not discovered. */
public record ResolvedRunPlan(
        List<ProblemExecutionRequest> problems,
        List<ProblemId> missingProblems,
        List<Integer> editionsWithoutProblems
) {
    /** Creates a resolved plan with immutable lists. */
    public ResolvedRunPlan {
        Objects.requireNonNull(problems, "problems must not be null");
        Objects.requireNonNull(missingProblems, "missingProblems must not be null");
        Objects.requireNonNull(editionsWithoutProblems, "editionsWithoutProblems must not be null");
        problems = List.copyOf(problems);
        missingProblems = List.copyOf(missingProblems);
        editionsWithoutProblems = List.copyOf(editionsWithoutProblems);
    }
}
