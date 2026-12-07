package io.github.enchf.aoc.cli;

import java.nio.file.Path;
import java.util.Locale;

final class PuzzleFiles {
    static final String DESCRIPTION = "description.md";

    private PuzzleFiles() { }

    static Path dayDirectory(int year, int day) {
        return Path.of("src/main/resources/aoc", Integer.toString(year), String.format(Locale.ROOT, "day-%02d", day));
    }
}
