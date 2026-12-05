package pathfinder.exceptions;

/**
 * Thrown by a search when the end cell can't be reached from the start
 * (for example, it is completely surrounded by walls).
 * <p>
 * It is a checked exception: "no path" is a normal outcome the caller must
 * handle (show a message), not a programming bug. It also carries how many
 * cells were explored, so the GUI can still show statistics.
 */
public class NoPathFoundException extends Exception {

    private final int visitedCount;

    public NoPathFoundException(String algorithmName, int visitedCount) {
        super(algorithmName + " found no path (explored " + visitedCount + " cells)");
        this.visitedCount = visitedCount;
    }

    public int getVisitedCount() {
        return visitedCount;
    }
}
