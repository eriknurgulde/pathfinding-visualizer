package pathfinder.model;

import java.util.List;

/**
 * The outcome of a successful search.
 *
 * @param algorithmName which algorithm produced it
 * @param path          cells from start to end, both included
 * @param visitedCount  how many cells the algorithm explored before it reached the end
 * @param pathCost      sum of the costs of the cells on the path (mud counts 5)
 */
public record SearchResult(String algorithmName, List<Position> path, int visitedCount, int pathCost) {

    public SearchResult {
        path = List.copyOf(path);   // defensive, unmodifiable copy: a record should be immutable
    }

    /** Number of steps (moves) on the path. */
    public int pathLength() {
        return path.size() - 1;
    }
}
