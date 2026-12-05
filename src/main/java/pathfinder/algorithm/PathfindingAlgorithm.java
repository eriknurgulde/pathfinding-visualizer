package pathfinder.algorithm;

import pathfinder.exceptions.NoPathFoundException;
import pathfinder.model.Grid;
import pathfinder.model.SearchResult;

/**
 * Pattern: Strategy.
 * <p>
 * Every search algorithm implements this interface, so the rest of the program
 * (controller, race mode, tests) can run any of them without knowing which one
 * it is. Adding a new algorithm means adding one class, without touching the GUI.
 */
public interface PathfindingAlgorithm {

    String getName();

    /** A short explanation shown in the side panel. */
    String getDescription();

    /**
     * Searches for a path from the grid's start to its end.
     *
     * @throws NoPathFoundException if the end can't be reached
     * @throws InterruptedException if the user stopped the search
     */
    SearchResult search(Grid grid, SearchObserver observer)
            throws NoPathFoundException, InterruptedException;
}
