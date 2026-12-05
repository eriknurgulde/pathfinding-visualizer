package pathfinder.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The maze: a rectangle of cells plus a start and an end position.
 * <p>
 * This is the Model in MVC. It contains no Swing code at all, so the same class
 * is used by the GUI, by the algorithms, by file loading and by unit tests.
 * Every change notifies the registered {@link GridListener}s (Observer pattern).
 */
public class Grid {

    public static final int MIN_SIZE = 5;
    public static final int MAX_SIZE = 100;

    /** Row/column offsets for the 4 neighbours: up, right, down, left. */
    private static final int[][] DIRECTIONS = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};

    // Not final: restore() can replace the whole maze, even with a different size (loading a file).
    private int rows;
    private int cols;
    private CellType[][] cells;
    private Position start;
    private Position end;

    // ArrayList: observers are only added, removed and iterated in order, never looked up.
    private final List<GridListener> listeners = new ArrayList<>();

    /**
     * Creates an empty grid with the start on the left and the end on the right.
     *
     * @throws IllegalArgumentException if a dimension is outside MIN_SIZE..MAX_SIZE
     */
    public Grid(int rows, int cols) {
        if (rows < MIN_SIZE || rows > MAX_SIZE || cols < MIN_SIZE || cols > MAX_SIZE) {
            throw new IllegalArgumentException("Grid size must be between " + MIN_SIZE
                    + " and " + MAX_SIZE + ", got " + rows + "x" + cols);
        }
        this.rows = rows;
        this.cols = cols;
        this.cells = new CellType[rows][cols];
        fillWith(CellType.EMPTY);
        this.start = new Position(rows / 2, cols / 4);
        this.end = new Position(rows / 2, cols - 1 - cols / 4);
    }

    // ---------------------------------------------------------------- queries

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Position getStart() {
        return start;
    }

    public Position getEnd() {
        return end;
    }

    public boolean isInBounds(Position p) {
        return p.row() >= 0 && p.row() < rows && p.col() >= 0 && p.col() < cols;
    }

    public CellType getCell(Position p) {
        return cells[p.row()][p.col()];
    }

    /** The cost of stepping into {@code p} (1 for empty, 5 for mud). */
    public int getCost(Position p) {
        return getCell(p).getCost();
    }

    /**
     * Returns the walkable cells next to {@code p} (no diagonals).
     * This is the only place the algorithms learn how the grid is connected.
     */
    public List<Position> getNeighbors(Position p) {
        List<Position> result = new ArrayList<>(4);
        for (int[] d : DIRECTIONS) {
            Position next = new Position(p.row() + d[0], p.col() + d[1]);
            if (isInBounds(next) && getCell(next).isWalkable()) {
                result.add(next);
            }
        }
        return result;
    }

    // ---------------------------------------------------------------- changes

    /**
     * Sets one cell. Start and end cells can't be turned into walls or mud.
     *
     * @return true if the grid actually changed
     */
    public boolean setCell(Position p, CellType type) {
        if (!isInBounds(p) || getCell(p) == type) {
            return false;
        }
        if (type != CellType.EMPTY && (p.equals(start) || p.equals(end))) {
            return false;
        }
        cells[p.row()][p.col()] = type;
        fireGridChanged();
        return true;
    }

    /**
     * Moves the start. The cell underneath becomes empty so the start is always walkable.
     *
     * @return false if the position is outside the grid or on the end
     */
    public boolean setStart(Position p) {
        if (!isInBounds(p) || p.equals(end)) {
            return false;
        }
        cells[p.row()][p.col()] = CellType.EMPTY;
        start = p;
        fireGridChanged();
        return true;
    }

    /** Moves the end; same rules as {@link #setStart(Position)}. */
    public boolean setEnd(Position p) {
        if (!isInBounds(p) || p.equals(start)) {
            return false;
        }
        cells[p.row()][p.col()] = CellType.EMPTY;
        end = p;
        fireGridChanged();
        return true;
    }

    /**
     * Moves both endpoints at once (used by maze generators and file loading,
     * where moving one first could collide with the old position of the other).
     *
     * @throws IllegalArgumentException if they are equal or outside the grid
     */
    public void setEndpoints(Position newStart, Position newEnd) {
        if (!isInBounds(newStart) || !isInBounds(newEnd) || newStart.equals(newEnd)) {
            throw new IllegalArgumentException("Invalid start/end: " + newStart + ", " + newEnd);
        }
        start = newStart;
        end = newEnd;
        cells[start.row()][start.col()] = CellType.EMPTY;
        cells[end.row()][end.col()] = CellType.EMPTY;
        fireGridChanged();
    }

    /** Removes every wall and mud cell, keeping start and end. */
    public void clear() {
        fill(CellType.EMPTY);
    }

    /** Sets every cell to {@code type}; the start and end cells always stay empty. */
    public void fill(CellType type) {
        fillWith(type);
        cells[start.row()][start.col()] = CellType.EMPTY;
        cells[end.row()][end.col()] = CellType.EMPTY;
        fireGridChanged();
    }

    /**
     * Replaces this grid's contents (size, cells, start, end) with a copy of
     * {@code source}. Used by undo/redo, maze generation and loading. The grid
     * object stays the same, so every view and controller keeps working with it.
     */
    public void restore(Grid source) {
        rows = source.rows;
        cols = source.cols;
        cells = new CellType[rows][];
        for (int r = 0; r < rows; r++) {
            cells[r] = source.cells[r].clone();
        }
        start = source.start;
        end = source.end;
        fireGridChanged();
    }

    /** Returns an independent deep copy (without listeners). */
    public Grid copy() {
        Grid copy = new Grid(rows, cols);
        for (int r = 0; r < rows; r++) {
            System.arraycopy(cells[r], 0, copy.cells[r], 0, cols);
        }
        copy.start = start;   // Position is immutable, so sharing it is safe
        copy.end = end;
        return copy;
    }

    private void fillWith(CellType type) {
        for (CellType[] row : cells) {
            Arrays.fill(row, type);
        }
    }

    // ---------------------------------------------------------------- Observer

    public void addListener(GridListener listener) {
        listeners.add(listener);
    }

    public void removeListener(GridListener listener) {
        listeners.remove(listener);
    }

    private void fireGridChanged() {
        for (GridListener listener : listeners) {
            listener.gridChanged(this);
        }
    }
}
