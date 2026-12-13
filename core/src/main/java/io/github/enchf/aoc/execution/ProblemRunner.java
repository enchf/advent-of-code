package io.github.enchf.aoc.execution;

import io.github.enchf.aoc.api.PartOneSolver;
import io.github.enchf.aoc.api.PartTwoSolver;
import io.github.enchf.aoc.discovery.DiscoveryReport;
import io.github.enchf.aoc.discovery.ProblemDescriptor;
import io.github.enchf.aoc.discovery.ProblemDiscovery;
import io.github.enchf.aoc.discovery.PuzzlePart;
import io.github.enchf.aoc.input.InputLoadException;
import io.github.enchf.aoc.input.InputLoader;
import io.github.enchf.aoc.input.InputSelection;
import io.github.enchf.aoc.input.PuzzleInput;
import io.github.enchf.aoc.result.PartExecutionResult;
import io.github.enchf.aoc.result.ProblemExecutionResult;
import io.github.enchf.aoc.result.RunIssue;
import io.github.enchf.aoc.result.RunReport;

import java.lang.reflect.InvocationTargetException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Coordinates discovery, input loading, solver execution, and result collection. */
public final class ProblemRunner {
    private final ProblemDiscovery problemDiscovery;
    private final InputLoader inputLoader;
    private final RunPlanResolver planResolver;

    /** Creates a runner with the discovery and input services to use. */
    public ProblemRunner(ProblemDiscovery problemDiscovery, InputLoader inputLoader) {
        this(problemDiscovery, inputLoader, new RunPlanResolver());
    }

    /** Creates a runner with explicit discovery, input, and plan resolution services. */
    public ProblemRunner(ProblemDiscovery problemDiscovery,
                         InputLoader inputLoader,
                         RunPlanResolver planResolver) {
        this.problemDiscovery = Objects.requireNonNull(problemDiscovery, "problemDiscovery must not be null");
        this.inputLoader = Objects.requireNonNull(inputLoader, "inputLoader must not be null");
        this.planResolver = Objects.requireNonNull(planResolver, "planResolver must not be null");
    }

    /** Executes a plan without progress callbacks. */
    public RunReport run(RunPlan plan) {
        return run(plan, RunListener.noop());
    }

    /** Executes a plan and sends progress notifications to the supplied listener. */
    public RunReport run(RunPlan plan, RunListener listener) {
        Objects.requireNonNull(plan, "plan must not be null");
        Objects.requireNonNull(listener, "listener must not be null");
        long runStarted = System.nanoTime();
        listener.onRunStarted(plan);

        DiscoveryReport discoveryReport = problemDiscovery.discover();
        ResolvedRunPlan resolvedPlan = planResolver.resolve(plan, discoveryReport);
        List<ProblemExecutionResult> results = new ArrayList<>();
        List<RunIssue> issues = new ArrayList<>();

        for (ProblemId missingProblem : resolvedPlan.missingProblems()) {
            issues.add(new RunIssue(missingProblem.displayName(),
                    "The requested problem was not found", null));
        }
        for (Integer missingEdition : resolvedPlan.editionsWithoutProblems()) {
            issues.add(new RunIssue(String.valueOf(missingEdition),
                    "No problems were discovered for the requested edition", null));
        }

        for (ProblemExecutionRequest request : resolvedPlan.problems()) {
            executeRequest(request, listener, results, issues);
        }

        RunReport report = new RunReport(
                discoveryReport,
                results,
                issues,
                Duration.ofNanos(System.nanoTime() - runStarted));
        listener.onRunFinished(report);
        return report;
    }

    private void executeRequest(ProblemExecutionRequest request,
                               RunListener listener,
                               List<ProblemExecutionResult> results,
                               List<RunIssue> issues) {
        for (InputSelection selection : request.inputs()) {
            List<PuzzleInput> inputs;
            try {
                inputs = inputLoader.load(request.problem(), selection);
                if (inputs == null || inputs.isEmpty()) {
                    throw new InputLoadException("Input loader returned no inputs for " + selection.description());
                }
            } catch (InputLoadException exception) {
                issues.add(new RunIssue("[" + request.problem().language().displayName() + "] " + request.problem().edition() + "/"
                        + String.format(java.util.Locale.ROOT, "%02d", request.problem().day()) + " " + selection.description(),
                        exception.getMessage(), exception));
                continue;
            }

            for (PuzzleInput input : inputs) {
                listener.onProblemStarted(request.problem(), input);
                long problemStarted = System.nanoTime();
                List<PartExecutionResult> partResults = new ArrayList<>();
                for (PuzzlePart part : List.of(PuzzlePart.ONE, PuzzlePart.TWO)) {
                    if (!request.parts().contains(part)) {
                        continue;
                    }
                    PartExecutionResult result = executePart(request.problem(), input, part);
                    partResults.add(result);
                    listener.onPartFinished(request.problem(), input, result);
                }

                ProblemExecutionResult result = new ProblemExecutionResult(
                        request.problem(),
                        input,
                        partResults,
                        Duration.ofNanos(System.nanoTime() - problemStarted));
                results.add(result);
                listener.onProblemFinished(result);
            }
        }
    }

    private static PartExecutionResult executePart(ProblemDescriptor problem,
                                                   PuzzleInput input,
                                                   PuzzlePart part) {
        long started = System.nanoTime();
        if (!problem.parts().contains(part)) {
            return PartExecutionResult.failed(part,
                    Duration.ofNanos(System.nanoTime() - started),
                    new IllegalStateException("Solver does not implement part " + part));
        }

        try {
            Object solver = problem.solverClass().getConstructor().newInstance();
            String answer = switch (part) {
                case ONE -> ((PartOneSolver) solver).solvePartOne(input.content());
                case TWO -> ((PartTwoSolver) solver).solvePartTwo(input.content());
            };
            if (answer == null) {
                throw new IllegalStateException("Solver returned a null answer for part " + part);
            }
            return PartExecutionResult.succeeded(part, answer,
                    Duration.ofNanos(System.nanoTime() - started));
        } catch (InvocationTargetException exception) {
            return failedUnlessFatal(part, started,
                    exception.getCause() == null ? exception : exception.getCause(), problem.solverClass());
        } catch (Throwable exception) {
            // Kotlin's TODO() and Scala's ??? throw Errors, and JVM languages without checked
            // exceptions can throw undeclared ones; only VM-level failures stop the run.
            return failedUnlessFatal(part, started, exception, problem.solverClass());
        }
    }

    private static PartExecutionResult failedUnlessFatal(PuzzlePart part, long started, Throwable error) {
        return failedUnlessFatal(part, started, error, null);
    }

    private static PartExecutionResult failedUnlessFatal(PuzzlePart part, long started, Throwable error,
                                                         Class<?> solverClass) {
        if (error instanceof VirtualMachineError fatal) {
            throw fatal;
        }
        if (error instanceof ThreadDeath fatal) {
            throw fatal;
        }
        StackTraceElement location = solverClass == null ? null : findSolverFrame(error, solverClass);
        return PartExecutionResult.failed(part, Duration.ofNanos(System.nanoTime() - started), error, location);
    }

    private static StackTraceElement findSolverFrame(Throwable error, Class<?> solverClass) {
        String solverName = solverClass.getName();
        for (StackTraceElement frame : error.getStackTrace()) {
            String frameClass = frame.getClassName();
            if ((frameClass.equals(solverName) || frameClass.startsWith(solverName + "$"))
                    && frame.getLineNumber() > 0) {
                return frame;
            }
        }
        return null;
    }
}
