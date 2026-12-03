package io.github.enchf.aoc.result;

import io.github.enchf.aoc.discovery.DiscoveryReport;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/** Summarizes discovery diagnostics, executed problems, runtime issues, and total duration. */
public record RunReport(
        DiscoveryReport discoveryReport,
        List<ProblemExecutionResult> results,
        List<RunIssue> issues,
        Duration duration
) {
    /** Creates a run report with immutable result and issue lists. */
    public RunReport {
        Objects.requireNonNull(discoveryReport, "discoveryReport must not be null");
        Objects.requireNonNull(results, "results must not be null");
        Objects.requireNonNull(issues, "issues must not be null");
        Objects.requireNonNull(duration, "duration must not be null");
        results = List.copyOf(results);
        issues = List.copyOf(issues);
        if (duration.isNegative()) {
            throw new IllegalArgumentException("duration must not be negative");
        }
    }
}
