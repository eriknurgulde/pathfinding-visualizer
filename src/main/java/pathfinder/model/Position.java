package pathfinder.model;

/**
 * An immutable (row, column) coordinate on the grid.
 * <p>
 * It is a {@code record}, so Java generates {@code equals()} and {@code hashCode()}
 * from both fields. That is what lets the search algorithms put positions into
 * {@code HashSet<Position>} and use them as keys in {@code HashMap<Position, ...>}.
 */
public record Position(int row, int col) {

    /**
     * Manhattan distance |dRow| + |dCol|: the number of steps between two cells
     * when you can only move up, down, left or right. Used as the A* heuristic.
     */
    public int manhattanDistanceTo(Position other) {
        return Math.abs(row - other.row) + Math.abs(col - other.col);
    }

    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }
}
