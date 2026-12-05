package pathfinder.algorithm;

import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Depth-First Search: the frontier is a LIFO stack, so it follows one corridor
 * as deep as possible before backtracking. It finds *a* path, usually a long
 * and winding one. It is not a shortest-path algorithm.
 */
public class DfsSearch extends AbstractSearch {

    // Deque used as a stack (LIFO): push/pop at the same end.
    // ArrayDeque replaces the old java.util.Stack class (which is synchronized and slower).
    private Deque<Position> frontier;

    @Override
    public String getName() {
        return "Depth-First Search";
    }

    @Override
    public String getDescription() {
        return "Goes as deep as possible along one route using a stack (LIFO), then backtracks. "
                + "Finds a path, but usually not a short one.";
    }

    @Override
    protected void resetFrontier() {
        frontier = new ArrayDeque<>();
    }

    @Override
    protected void addToFrontier(Position p, int costFromStart, Grid grid) {
        frontier.push(p);
    }

    @Override
    protected Position pollFrontier() {
        return frontier.pop();
    }

    @Override
    protected boolean isFrontierEmpty() {
        return frontier.isEmpty();
    }

    /**
     * A cell pushed again by a later neighbour moves to the top of the stack and
     * remembers the newer parent. That is what makes the search go "deep".
     */
    @Override
    protected boolean shouldUpdate(Integer oldCost, int newCost) {
        return true;
    }
}
