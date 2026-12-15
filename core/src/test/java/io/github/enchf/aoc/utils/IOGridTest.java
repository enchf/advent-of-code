package io.github.enchf.aoc.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IOGridTest {
    @Test
    void convertsInputIntoRowsAndPreservesSpacesAndLineEndings() {
        Grid grid = IO.toGrid("  A \r\n B \r\n  ");

        assertEquals(3, grid.height());
        assertEquals(4, grid.width());
        assertEquals("  A ", grid.row(0).orElseThrow());
        assertEquals(" B ", grid.row(1).orElseThrow());
        assertEquals("  ", grid.row(2).orElseThrow());
        assertEquals(" ", grid.valueAt(new Grid.Position(0, 0)).orElseThrow());
    }

    @Test
    void emptyInputCreatesAnEmptyGrid() {
        Grid grid = IO.toGrid("");

        assertEquals(0, grid.height());
        assertEquals(0, grid.width());
    }
}
