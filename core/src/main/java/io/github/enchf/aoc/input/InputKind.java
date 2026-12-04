package io.github.enchf.aoc.input;

/** Identifies the origin of a puzzle input. */
public enum InputKind {
    /** The user's official Advent of Code input. */
    OFFICIAL,

    /** An example input associated with the puzzle. */
    SAMPLE,

    /** Input supplied directly by the caller. */
    CUSTOM
}
