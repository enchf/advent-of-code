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

    @Test
    void linesAcceptsCrlfAndCrLineEndings() {
        assertEquals(List.of("10", "20", "30"), IO.lines("10\r\n20\r\n30\r\n"));
        assertEquals(List.of("10", "20", "30"), IO.lines("10\r20\r30"));
        assertEquals(List.of(1, 2), IO.inputLinesAs("1\r\n2\r\n", Integer::parseInt));
    }
}
