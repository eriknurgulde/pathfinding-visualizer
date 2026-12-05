package pathfinder.algorithm;

import pathfinder.exceptions.NoPathFoundException;
import pathfinder.model.Grid;
import pathfinder.model.Position;
import pathfinder.model.SearchResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Pattern: Template Method.
 * <p>
 * BFS, DFS, Dijkstra, A* and Greedy all follow the same loop:
 * <ol>
 *   <li>take the next cell out of the "frontier" (cells waiting to be explored),</li>
 *   <li>stop if it is the end,</li>
 *   <li>otherwise add its neighbours to the frontier.</li>
 * </ol>
 * The ONLY real difference is which kind of collection the frontier is and in
 * which order it hands cells back. So {@link #search} (the template method) is
 * written once here and is {@code final}; subclasses fill in the frontier
 * "hooks": {@link #resetFrontier}, {@link #addToFrontier}, {@link #pollFrontier},
 * {@link #isFrontierEmpty} and {@link #shouldUpdate}.
 * <p>
 * A new frontier is created for every search, so each algorithm object should
 * run one search at a time ({@link AlgorithmFactory} creates a fresh one each run).
 */
public abstract class AbstractSearch implements PathfindingAlgorithm {

    @Override
    public final SearchResult search(Grid grid, SearchObserver observer)
            throws NoPathFoundException, InterruptedException {

        Position start = grid.getStart();
        Position end = grid.getEnd();

        // HashSet: "have I already explored this cell?" must be O(1), it is asked for every neighbour.
        Set<Position> visited = new HashSet<>();
        // HashMap: for each discovered cell, the cell we came from. Walking it backwards gives the path.
        Map<Position, Position> cameFrom = new HashMap<>();
        // HashMap: cheapest known cost from the start to each discovered cell.
        Map<Position, Integer> costSoFar = new HashMap<>();

        resetFrontier();
        costSoFar.put(start, 0);
        addToFrontier(start, 0, grid);

        while (!isFrontierEmpty()) {
            if (Thread.currentThread().isInterrupted()) {
                throw new InterruptedException("Search stopped");
            }
            Position current = pollFrontier();
            if (!visited.add(current)) {
                continue;   // already explored (a cell can be in a priority queue more than once)
            }
            observer.onVisited(current);

            if (current.equals(end)) {
                List<Position> path = buildPath(cameFrom, start, end);
                return new SearchResult(getName(), path, visited.size(), pathCost(grid, path));
            }

            for (Position next : grid.getNeighbors(current)) {
                if (visited.contains(next)) {
                    continue;
                }
                int newCost = costSoFar.get(current) + grid.getCost(next);
                if (shouldUpdate(costSoFar.get(next), newCost)) {
                    costSoFar.put(next, newCost);
                    cameFrom.put(next, current);
                    addToFrontier(next, newCost, grid);
                    observer.onFrontier(next);
                }
            }
        }
        throw new NoPathFoundException(getName(), visited.size());
    }

    // ---------------------------------------------------------------- hooks for subclasses

    /** Creates an empty frontier before a new search. */
    protected abstract void resetFrontier();

    /**
     * Adds a cell to the frontier.
     *
     * @param costFromStart cost of the best known route from the start to this cell
     */
    protected abstract void addToFrontier(Position p, int costFromStart, Grid grid);

    /** Removes and returns the cell to explore next. This decides how the algorithm behaves. */
    protected abstract Position pollFrontier();

    protected abstract boolean isFrontierEmpty();

    /**
     * Decides whether a neighbour should be (re)added to the frontier.
     * The default only accepts cells that were never seen before (BFS, Greedy).
     *
     * @param oldCost best cost known so far, or null if the cell was never discovered
     * @param newCost cost of the route through the current cell
     */
    protected boolean shouldUpdate(Integer oldCost, int newCost) {
        return oldCost == null;
    }

    // ---------------------------------------------------------------- helpers

    /** Follows the cameFrom links backwards from the end, then reverses the list. */
    private static List<Position> buildPath(Map<Position, Position> cameFrom, Position start, Position end) {
        List<Position> path = new ArrayList<>();
        for (Position p = end; p != null; p = cameFrom.get(p)) {
            path.add(p);
            if (p.equals(start)) {
                break;
            }
        }
        Collections.reverse(path);
        return path;
    }

    /** Sum of the costs of every cell on the path except the start (you don't step into it). */
    private static int pathCost(Grid grid, List<Position> path) {
        return path.stream()
                .skip(1)
                .mapToInt(grid::getCost)
                .sum();
    }
}
