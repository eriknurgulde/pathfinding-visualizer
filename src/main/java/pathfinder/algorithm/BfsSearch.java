package pathfinder.algorithm;

import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Breadth-First Search: the frontier is a FIFO queue, so cells are explored in
 * "rings" around the start. It finds the path with the fewest steps, but it
 * ignores cell costs, so it happily walks straight through mud.
 */
public class BfsSearch extends AbstractSearch {

    // Queue (FIFO): the first cell discovered is the first explored.
    // ArrayDeque is faster than LinkedList and doesn't allocate a node per element.
    private Queue<Position> frontier;

    @Override
    public String getName() {
        return "Breadth-First Search";
    }

    @Override
    public String getDescription() {
        return "Explores in rings around the start using a queue (FIFO). "
                + "Finds the path with the fewest steps, but ignores mud cost.";
    }

    @Override
    protected void resetFrontier() {
        frontier = new ArrayDeque<>();
    }

    @Override
    protected void addToFrontier(Position p, int costFromStart, Grid grid) {
        frontier.offer(p);
    }

    @Override
    protected Position pollFrontier() {
        return frontier.poll();
    }

    @Override
    protected boolean isFrontierEmpty() {
        return frontier.isEmpty();
    }
}
