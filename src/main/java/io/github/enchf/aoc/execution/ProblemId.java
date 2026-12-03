package io.github.enchf.aoc.execution;

import java.util.Locale;

/** Identifies a puzzle by its edition year and day. */
public record ProblemId(int edition, int day) {
    /** Creates a problem identifier and validates the Advent of Code day range. */
    public ProblemId {
        if (edition < 2015) {
            throw new IllegalArgumentException("Edition must be 2015 or later");
        }
        if (day < 1 || day > 25) {
            throw new IllegalArgumentException("Day must be between 1 and 25");
        }
    }

    /** Returns this identifier in a compact year/day form. */
    public String displayName() {
        return edition + "/" + String.format(Locale.ROOT, "%02d", day);
    }
}
