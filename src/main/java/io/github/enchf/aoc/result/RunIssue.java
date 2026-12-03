package io.github.enchf.aoc.result;

import java.util.Objects;

/** Describes a non-fatal issue encountered while preparing or running a plan. */
public record RunIssue(String target, String message, Throwable cause) {
    /** Creates a run issue. The cause may be {@code null} when unavailable. */
    public RunIssue {
        Objects.requireNonNull(target, "target must not be null");
        Objects.requireNonNull(message, "message must not be null");
    }
}
