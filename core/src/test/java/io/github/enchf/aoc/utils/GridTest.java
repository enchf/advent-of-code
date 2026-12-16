package io.github.enchf.aoc.utils;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GridTest {
    @Test
    void rectangularGridValidatesRowsAndExposesItsCommonWidth() {
        Grid.RectangularGrid grid = Grid.rectangular(List.of("abc", "def"));

        assertEquals(2, grid.height());
        assertEquals(3, grid.width());
        assertTrue(grid.exists(new Grid.Position(1, 2)));
        assertEquals("f", grid.valueAt(new Grid.Position(1, 2)).orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> Grid.rectangular(List.of("abc", "de")));
    }

    @Test
    void directionOffsetsMoveFromTheGivenPosition() {
        Grid.Position origin = new Grid.Position(4, 7);

        assertEquals(new Grid.Position(3, 8), Grid.Direction.UP_RIGHT.from(origin));
        assertEquals(-1, Grid.Direction.UP.rowOffset());
        assertEquals(1, Grid.Direction.RIGHT.columnOffset());
        assertEquals(8, Grid.Direction.all().size());
    }

    @Test
    void raggedGridUsesEachRowsActualLength() {
        Grid grid = Grid.ragged(List.of("abcd", "xy", "yz"));

        assertEquals(4, grid.width());
        assertTrue(grid.exists(new Grid.Position(0, 3)));
        assertFalse(grid.exists(new Grid.Position(1, 2)));
        assertFalse(grid.valueAt(new Grid.Position(1, 2)).isPresent());
        assertEquals("axy", grid.column(0).orElseThrow());
        assertEquals("byz", grid.column(1).orElseThrow());
        assertEquals("d  ", grid.column(3).orElseThrow());
        assertFalse(grid.column(4).isPresent());
    }

    @Test
    void raggedColumnPreservesRowAlignmentForMissingCells() {
        Grid grid = Grid.ragged(List.of("abcd", "x", "yzq"));

        assertEquals("c q", grid.column(2).orElseThrow());
    }

    @Test
    void iteratesAllCellsInRowMajorOrderAsAStreamAndList() {
        Grid grid = Grid.rectangular(List.of("ab", "cd"));
        List<Grid.Cell> expected = List.of(
                new Grid.Cell(new Grid.Position(0, 0), "a"),
                new Grid.Cell(new Grid.Position(0, 1), "b"),
                new Grid.Cell(new Grid.Position(1, 0), "c"),
                new Grid.Cell(new Grid.Position(1, 1), "d"));

        assertEquals(expected, grid.cells().toList());
        assertEquals(expected, grid.cellsList());
    }

    @Test
    void iteratesOnlyExistingCellsInRaggedRowsAndPreservesSpaces() {
        Grid grid = Grid.ragged(List.of("a ", "bc", ""));

        assertEquals(List.of(
                        new Grid.Cell(new Grid.Position(0, 0), "a"),
                        new Grid.Cell(new Grid.Position(0, 1), " "),
                        new Grid.Cell(new Grid.Position(1, 0), "b"),
                        new Grid.Cell(new Grid.Position(1, 1), "c")),
                grid.cellsList());
    }

    @Test
    void emptyGridHasNoCells() {
        Grid grid = Grid.ragged(List.of());

        assertTrue(grid.cells().toList().isEmpty());
        assertTrue(grid.cellsList().isEmpty());
    }

    @Test
    void trimsRaggedGridToAnExplicitRectangularGrid() {
        Grid.RectangularGrid trimmed = Grid.ragged(List.of("abcd", "xy", "123")).trimToShortestRow();

        assertEquals(List.of("ab", "xy", "12"), List.of(
                trimmed.row(0).orElseThrow(), trimmed.row(1).orElseThrow(), trimmed.row(2).orElseThrow()));
        assertEquals(2, trimmed.width());
    }

    @Test
    void trimmingAnEmptyGridProducesAnEmptyRectangularGrid() {
        assertEquals(0, Grid.ragged(List.of()).trimToShortestRow().width());
        assertFalse(Grid.rectangular(List.of()).exists(new Grid.Position(0, 0)));
    }

    @Test
    void findsFourAndEightNeighborsOnlyAtExistingCells() {
        Grid grid = Grid.ragged(List.of("abc", "xy", "yz"));
        Grid.Position origin = new Grid.Position(0, 0);

        assertEquals(List.of(Grid.Direction.DOWN, Grid.Direction.RIGHT),
                grid.neighbors4(origin).stream().map(Grid.Neighbor::direction).toList());
        assertEquals(List.of(Grid.Direction.DOWN, Grid.Direction.RIGHT, Grid.Direction.DOWN_RIGHT),
                grid.neighbors8(origin).stream().map(Grid.Neighbor::direction).toList());
        assertTrue(grid.neighbors8(new Grid.Position(1, 3)).isEmpty());
    }

    @Test
    void emptyGridHasZeroDimensionsAndNoCells() {
        Grid grid = Grid.ragged(List.of());

        assertEquals(0, grid.height());
        assertEquals(0, grid.width());
        assertFalse(grid.exists(new Grid.Position(0, 0)));
        assertEquals(0, grid.trimToShortestRow().height());
    }
}
