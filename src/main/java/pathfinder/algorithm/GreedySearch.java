package pathfinder.algorithm;

import pathfinder.model.Grid;
import pathfinder.model.Position;

/**
 * Greedy Best-First Search: only looks at the distance to the end and ignores
 * the cost so far. Very fast and goes straight for the target, but the path it
 * finds is often not the shortest.
 */
public class GreedySearch extends PriorityQueueSearch {

    @Override
    public String getName() {
        return "Greedy Best-First";
    }

    @Override
    public String getDescription() {
        return "Always moves toward the end (only the heuristic). "
                + "Usually the fastest to find a path, but the path is often not the best.";
    }

    @Override
    protected int priority(Position p, int costFromStart, Grid grid) {
        return p.manhattanDistanceTo(grid.getEnd());
    }
}
