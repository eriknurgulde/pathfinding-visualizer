package pathfinder.model;

/**
 * What a single grid cell contains.
 * <p>
 * Each type knows its own movement cost and the character used for it in
 * {@code .maze} files, so that knowledge lives in one place instead of being
 * spread over switch statements.
 */
public enum CellType {
    EMPTY('.', 1),
    MUD('~', 5),     // walkable but expensive: shows the difference between BFS and Dijkstra/A*
    WALL('#', -1);   // not walkable

    private final char symbol;
    private final int cost;

    CellType(char symbol, int cost) {
        this.symbol = symbol;
        this.cost = cost;
    }

    public char getSymbol() {
        return symbol;
    }

    /** The cost of stepping INTO a cell of this type. */
    public int getCost() {
        return cost;
    }

    public boolean isWalkable() {
        return cost > 0;
    }

    /**
     * Converts a file character back to a cell type.
     *
     * @throws IllegalArgumentException if the character is not a known symbol
     */
    public static CellType fromSymbol(char symbol) {
        for (CellType type : values()) {
            if (type.symbol == symbol) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown cell symbol: '" + symbol + "'");
    }
}
