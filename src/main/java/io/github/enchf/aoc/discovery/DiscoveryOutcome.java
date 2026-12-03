package io.github.enchf.aoc.discovery;

import java.util.List;
import java.util.Objects;

/**
 * Holds the successful items and non-fatal issues produced by a discovery step.
 *
 * @param <T> the type of discovered item
 * @param items items discovered successfully
 * @param issues issues encountered while discovering items
 */
public record DiscoveryOutcome<T>(List<T> items, List<DiscoveryIssue> issues) {
    /** Creates an outcome with immutable copies of its items and issues. */
    public DiscoveryOutcome {
        Objects.requireNonNull(items, "items must not be null");
        Objects.requireNonNull(issues, "issues must not be null");
        items = List.copyOf(items);
        issues = List.copyOf(issues);
    }
}
