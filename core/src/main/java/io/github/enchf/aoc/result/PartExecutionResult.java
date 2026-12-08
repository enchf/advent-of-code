package io.github.enchf.aoc.result;

import io.github.enchf.aoc.discovery.PuzzlePart;

import java.time.Duration;
import java.util.Objects;

/** Stores the outcome and timing for one puzzle part execution. */
public record PartExecutionResult(
        PuzzlePart part,
        ExecutionStatus status,
        String answer,
        Duration duration,
        Throwable error,
        StackTraceElement errorLocation
) {
    /** Creates a part execution result and validates its success/failure fields. */
    public PartExecutionResult {
        Objects.requireNonNull(part, "part must not be null");
        Objects.requireNonNull(status, "status must not be null");
        Objects.requireNonNull(duration, "duration must not be null");
        if (duration.isNegative()) {
            throw new IllegalArgumentException("duration must not be negative");
        }
        if (status == ExecutionStatus.SUCCEEDED && (answer == null || error != null)) {
            throw new IllegalArgumentException("A successful result requires an answer and no error");
        }
        if (status == ExecutionStatus.FAILED && error == null) {
            throw new IllegalArgumentException("A failed result requires an error");
        }
    }

    /** Maintains the original constructor shape for callers that do not provide a source location. */
    public PartExecutionResult(PuzzlePart part, ExecutionStatus status, String answer,
                               Duration duration, Throwable error) {
        this(part, status, answer, duration, error, null);
    }

    /** Creates a successful result. */
    public static PartExecutionResult succeeded(PuzzlePart part, String answer, Duration duration) {
        return new PartExecutionResult(part, ExecutionStatus.SUCCEEDED, answer, duration, null, null);
    }

    /** Creates a failed result. */
    public static PartExecutionResult failed(PuzzlePart part, Duration duration, Throwable error) {
        return failed(part, duration, error, null);
    }

    /** Creates a failed result with the source location of the solver frame that raised the error. */
    public static PartExecutionResult failed(PuzzlePart part, Duration duration, Throwable error,
                                             StackTraceElement errorLocation) {
        return new PartExecutionResult(part, ExecutionStatus.FAILED, null, duration,
                Objects.requireNonNull(error, "error must not be null"), errorLocation);
    }
}
