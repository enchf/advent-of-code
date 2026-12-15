package io.github.enchf.aoc.utils;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IOTest {
    @Test
    void linesTrimsOuterWhitespaceAndPreservesWhitespaceWithinLines() {
        assertEquals(List.of("first  ", "  second"), IO.lines("\n  first  \n  second \n"));
    }

    @Test
    void linesStreamProvidesTheInputLines() {
        assertEquals(List.of("alpha", "beta"), IO.linesStream("alpha\nbeta").toList());
    }

    @Test
    void inputLinesAsConvertsEachLine() {
        assertEquals(List.of(1, 2, 3), IO.inputLinesAs("1\n2\n3", Integer::parseInt));
    }
}
