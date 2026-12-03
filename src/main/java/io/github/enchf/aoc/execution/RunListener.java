package io.github.enchf.aoc.execution;

import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.enchf.aoc.input.PuzzleInput;
import io.github.enchf.aoc.result.PartExecutionResult;
import io.github.enchf.aoc.result.ProblemExecutionResult;
import io.github.enchf.aoc.result.RunReport;

/** Receives optional lifecycle notifications from a problem runner. */
public interface RunListener {
    /** Called after a run starts. */
    default void onRunStarted(RunPlan plan) { }

    /** Called immediately before the selected parts for a problem input are executed. */
    default void onProblemStarted(ProblemDescriptor problem, PuzzleInput input) { }

    /** Called after an individual part finishes. */
    default void onPartFinished(ProblemDescriptor problem, PuzzleInput input, PartExecutionResult result) { }

    /** Called after all selected parts for one problem input finish. */
    default void onProblemFinished(ProblemExecutionResult result) { }

    /** Called after the report has been assembled. */
    default void onRunFinished(RunReport report) { }

    /** Returns a listener that ignores all notifications. */
    static RunListener noop() {
        return new RunListener() { };
    }
}
