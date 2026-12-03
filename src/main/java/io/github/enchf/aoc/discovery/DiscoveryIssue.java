package io.github.enchf.aoc.discovery;

import java.util.List;
import java.util.Objects;

/** Describes a non-fatal issue encountered while discovering problem classes. */
public record DiscoveryIssue(List<String> classNames, String message, Throwable cause) {
    /** Creates a discovery issue. The cause may be {@code null} when unavailable. */
    public DiscoveryIssue {
        Objects.requireNonNull(classNames, "classNames must not be null");
        Objects.requireNonNull(message, "message must not be null");
        classNames = List.copyOf(classNames);
        if (classNames.isEmpty()) {
            throw new IllegalArgumentException("An issue must refer to at least one class");
        }
    }
}
