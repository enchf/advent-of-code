package io.github.enchf.aoc.input;

import java.util.Objects;

/** Contains the content and identifying metadata for one resolved puzzle input. */
public record PuzzleInput(InputKind kind, String name, String content) {
    /** Creates a puzzle input. */
    public PuzzleInput {
        Objects.requireNonNull(kind, "kind must not be null");
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(content, "content must not be null");
    }
}
