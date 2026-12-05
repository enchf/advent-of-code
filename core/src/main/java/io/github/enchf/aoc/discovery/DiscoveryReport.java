package io.github.enchf.aoc.discovery;

import java.util.List;
import java.util.Objects;

/**
 * Contains validated problem descriptors and non-fatal discovery issues.
 *
 * @param problems successfully discovered and validated problems
 * @param issues non-fatal issues from class loading, solver validation, or duplicate implementations of a puzzle in the same language
 */
public record DiscoveryReport(List<ProblemDescriptor> problems, List<DiscoveryIssue> issues) {
    /** Creates a report with immutable copies of its problems and issues. */
    public DiscoveryReport {
        Objects.requireNonNull(problems, "problems must not be null");
        Objects.requireNonNull(issues, "issues must not be null");
        problems = List.copyOf(problems);
        issues = List.copyOf(issues);
    }
}
