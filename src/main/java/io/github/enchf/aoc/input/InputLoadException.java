package io.github.enchf.aoc.input;

/** Signals that a requested puzzle input could not be resolved or read. */
public class InputLoadException extends RuntimeException {
    /** Creates an input loading exception with a message. */
    public InputLoadException(String message) {
        super(message);
    }

    /** Creates an input loading exception with a message and underlying cause. */
    public InputLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
