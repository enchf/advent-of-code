package io.github.enchf.aoc.utils;

import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * Provides utilities for converting Advent of Code puzzle input into lines.
 *
 * <p>Line-oriented methods trim whitespace at the beginning and end of the
 * input before splitting it into lines. LF, CRLF and CR line endings are
 * all accepted.
 */
@UtilityClass
public class IO {
    /**
     * Returns the input as a list of lines.
     *
     * @param input puzzle input text
     * @return the trimmed input split into lines
     */
    public List<String> lines(String input) {
        return inputLinesAs(input, Function.identity());
    }

    /**
     * Returns a stream of lines from the input.
     *
     * <p>The stream is backed by the input's trimmed text and can be consumed
     * only once.
     *
     * @param input puzzle input text
     * @return a stream containing the input lines
     */
    public Stream<String> linesStream(String input) {
        return Arrays.stream(input.trim().split("\\R"));
    }

    /**
     * Converts each input line and returns the converted values as a list.
     *
     * @param input puzzle input text
     * @param converter function applied to each line
     * @param <T> type produced by the converter
     * @return the converted input lines
     */
    public <T> List<T> inputLinesAs(String input, Function<String, T> converter) {
        return linesStream(input).map(converter).toList();
    }

    /**
     * Converts puzzle input into a grid, preserving leading and trailing spaces
     * in rows. Each input line represents a row. Line terminators are normalized,
     * and a final line terminator does not add an extra row.
     *
     * @param input puzzle input text
     * @return a ragged grid containing the input lines
     */
    public Grid toGrid(String input) {
        return Grid.ragged(parseGridRows(input));
    }

    /**
     * Converts puzzle input into a rectangular grid, preserving leading and trailing spaces
     * in rows. Each input line represents a row. Line terminators are normalized,
     * and a final line terminator does not add an extra row.
     *
     * @param input puzzle input text
     * @return a rectangular grid containing the input lines
     * @throws IllegalArgumentException if input rows have different widths
     */
    public Grid.RectangularGrid toRectangularGrid(String input) {
        return Grid.rectangular(parseGridRows(input));
    }

    private List<String> parseGridRows(String input) {
        if (input.isEmpty()) {
            return List.of();
        }
        String normalized = input.replace("\r\n", "\n").replace('\r', '\n');
        List<String> rows = new ArrayList<>(Arrays.asList(normalized.split("\\n", -1)));
        if (normalized.endsWith("\n")) {
            rows.remove(rows.size() - 1);
        }
        return rows;
    }
}
