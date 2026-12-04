package io.github.enchf.aoc.result;

/** Describes whether an individual puzzle part completed successfully. */
public enum ExecutionStatus {
    /** The solver returned an answer without throwing an exception. */
    SUCCEEDED,

    /** The solver could not be run or threw an exception. */
    FAILED
}
