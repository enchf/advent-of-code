package io.github.enchf.aoc.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Represents a character grid as an immutable list of rows.
 *
 * <p>Each row is stored as a string. Rows may have different lengths unless
 * the grid is created with {@link #rectangular(List)}.
 */
public class Grid {

    private final List<String> grid;

    /** A zero-based location in the grid. */
    public record Position(int row, int column) {
        /** Returns a new position one cell away in the given direction. */
        public Position move(Direction direction) {
            return move(direction, 1);
        }

        /**
         * Returns a new position moved the given number of cells in the given direction.
         *
         * @param direction direction to move
         * @param distance non-negative number of cells to move
         * @return the resulting position
         * @throws IllegalArgumentException if distance is negative
         * @throws ArithmeticException if the resulting coordinate overflows
         */
        public Position move(Direction direction, int distance) {
            Objects.requireNonNull(direction, "direction must not be null");
            if (distance < 0) {
                throw new IllegalArgumentException("distance must not be negative");
            }
            return new Position(
                    Math.addExact(row, Math.multiplyExact(direction.rowOffset(), distance)),
                    Math.addExact(column, Math.multiplyExact(direction.columnOffset(), distance)));
        }
    }

    /** Directions to adjacent cells, with offsets measured in rows and columns. */
    public enum Direction {
        UP(-1, 0),
        DOWN(1, 0),
        LEFT(0, -1),
        RIGHT(0, 1),
        UP_LEFT(-1, -1),
        UP_RIGHT(-1, 1),
        DOWN_LEFT(1, -1),
        DOWN_RIGHT(1, 1);

        private final int rowOffset;
        private final int columnOffset;

        Direction(int rowOffset, int columnOffset) {
            this.rowOffset = rowOffset;
            this.columnOffset = columnOffset;
        }

        /** Returns the row offset for this direction. */
        public int rowOffset() {
            return rowOffset;
        }

        /** Returns the column offset for this direction. */
        public int columnOffset() {
            return columnOffset;
        }

        /** Returns the position reached by applying this direction. */
        public Position from(Position position) {
            Objects.requireNonNull(position, "position must not be null");
            return position.move(this);
        }

        /** Returns directions for orthogonally adjacent cells. */
        public static List<Direction> neighbors4() {
            return List.of(UP, DOWN, LEFT, RIGHT);
        }

        /** Returns all eight adjacent directions. */
        public static List<Direction> all() {
            return Arrays.asList(values());
        }
    }

    /** A neighboring cell and the direction and value found there. */
    public record Neighbor(Direction direction, Position position, String value) {}

    /** A cell identified by its position and character value. */
    public record Cell(Position position, String value) {}

    /**
     * Creates a grid from its rows.
     *
     * @param data rows in top-to-bottom order
     */
    public Grid(List<String> data) {
        this.grid = List.copyOf(data);
    }

    /**
     * Creates a grid that requires every row to have the same width.
     *
     * @param rows rows in top-to-bottom order
     * @return a rectangular grid
     * @throws IllegalArgumentException if rows have different widths
     */
    public static RectangularGrid rectangular(List<String> rows) {
        return new RectangularGrid(rows);
    }

    /**
     * Creates a grid that preserves each row's own width.
     *
     * @param rows rows in top-to-bottom order
     * @return a grid that allows rows of different widths
     */
    public static RaggedGrid ragged(List<String> rows) {
        return new RaggedGrid(rows);
    }

    /**
     * Returns a rectangular grid containing each row truncated to the shortest
     * row width.
     *
     * @return a new rectangular grid trimmed to the shortest row
     */
    public RectangularGrid trimToShortestRow() {
        int shortestWidth = grid.stream().mapToInt(String::length).min().orElse(0);
        return rectangular(grid.stream().map(row -> row.substring(0, shortestWidth)).toList());
    }

    /** Returns the number of rows. */
    public int height() {
        return grid.size();
    }

    /**
     * Returns the common width for rectangular grids, or the maximum row width
     * for grids with rows of different lengths.
     *
     * @return the common or maximum row width
     */
    public int width() {
        return grid.stream().mapToInt(String::length).max().orElse(0);
    }

    /** Returns whether the zero-based row index is within the grid. */
    public boolean containsRow(int row) {
        return row >= 0 && row < height();
    }

    /** Returns whether the zero-based column index is within the grid's width. */
    public boolean containsColumn(int col) {
        return col >= 0 && col < width();
    }

    /** Returns whether the position refers to an actual cell, accounting for ragged rows. */
    public boolean exists(Position position) {
        Objects.requireNonNull(position, "position must not be null");
        return containsRow(position.row()) && position.column() >= 0
                && position.column() < grid.get(position.row()).length();
    }

    /**
     * Returns the character at the given zero-based row and column, when present.
     *
     * @return the character at the position, or an empty optional if the
     *         position is outside the grid or that row
     */
    public Optional<String> valueAt(Position position) {
        Objects.requireNonNull(position, "position must not be null");
        if (!exists(position)) {
            return Optional.empty();
        }
        return Optional.of(String.valueOf(grid.get(position.row()).charAt(position.column())));
    }

    /** Returns the cell value or throws if the position does not exist. */
    public String forceValueAt(Position position) {
        return valueAt(position).orElseThrow();
    }

    /** Returns the row at the given zero-based index, if present. */
    public Optional<String> row(int y) {
        return Optional.of(grid)
                .filter(g -> containsRow(y))
                .map(g -> g.get(y));
    }

    /**
     * Returns the characters at the given column, in row order.
     * Missing cells in ragged rows are represented by spaces to preserve
     * alignment with their row positions.
     *
     * @param x zero-based column index
     * @return the column with missing cells represented by spaces, or empty if
     *         the column index is outside the grid's width
     */
    public Optional<String> column(int x) {
        if (!containsColumn(x)) {
            return Optional.empty();
        }
        StringBuilder column = new StringBuilder();
        for (String row : grid) {
            column.append(x < row.length() ? row.charAt(x) : ' ');
        }
        return Optional.of(column.toString());
    }

    /**
     * Returns the cells in row-major order, omitting positions that do not exist
     * in ragged rows.
     *
     * @return a stream of existing cells
     */
    public Stream<Cell> cells() {
        return IntStream.range(0, grid.size())
                .boxed()
                .flatMap(rowIndex -> IntStream.range(0, grid.get(rowIndex).length())
                        .mapToObj(columnIndex -> new Cell(
                                new Position(rowIndex, columnIndex),
                                String.valueOf(grid.get(rowIndex).charAt(columnIndex)))));
    }

    /**
     * Returns all cells in row-major order as an immutable list.
     *
     * @return a list of existing cells
     */
    public List<Cell> cellsList() {
        return cells().toList();
    }

    /**
     * Returns the grid rows separated by line feeds, without padding ragged rows.
     *
     * @return the rows joined as text
     */
    @Override
    public String toString() {
        return String.join("\n", grid);
    }

    private List<Neighbor> directionsToNeighbor(Position position, List<Direction> directions) {
        Objects.requireNonNull(position, "position must not be null");
        if (!exists(position)) {
            return List.of();
        }
        List<Neighbor> neighbors = new ArrayList<>();
        for (Direction direction : directions) {
            Position neighborPosition = direction.from(position);
            if (exists(neighborPosition)) {
                neighbors.add(new Neighbor(direction, neighborPosition, forceValueAt(neighborPosition)));
            }
        }
        return List.copyOf(neighbors);
    }

    /** Returns existing up, down, left, and right neighbors in that order. */
    public List<Neighbor> neighbors4(Position position) {
        return directionsToNeighbor(position, Direction.neighbors4());
    }

    /** Returns all existing adjacent neighbors, including diagonals. */
    public List<Neighbor> neighbors8(Position position) {
        return directionsToNeighbor(position, Direction.all());
    }

    /** Grid whose rows may have different widths. */
    public static final class RaggedGrid extends Grid {
        private RaggedGrid(List<String> rows) {
            super(rows);
        }
    }

    /** Grid whose rows all have the same width. */
    public static final class RectangularGrid extends Grid {
        private RectangularGrid(List<String> rows) {
            super(validateRows(rows));
        }

        private static List<String> validateRows(List<String> rows) {
            List<String> copy = List.copyOf(rows);
            if (!copy.isEmpty()) {
                int expectedWidth = copy.get(0).length();
                if (copy.stream().anyMatch(row -> row.length() != expectedWidth)) {
                    throw new IllegalArgumentException("All rows in a rectangular grid must have the same width");
                }
            }
            return copy;
        }
    }
}
