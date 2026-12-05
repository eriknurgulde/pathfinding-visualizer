package pathfinder.algorithm;

import pathfinder.model.Grid;
import pathfinder.model.Position;

/**
 * A*: Dijkstra plus a guess of the remaining distance (the heuristic).
 * Priority = cost so far + Manhattan distance to the end. Because the guess
 * never overestimates (every step costs at least 1), A* still finds the cheapest
 * path, but it explores far fewer cells than Dijkstra.
 */
public class AStarSearch extends DijkstraSearch {

    @Override
    public String getName() {
        return "A*";
    }

    @Override
    public String getDescription() {
        return "Dijkstra plus a guess of the remaining distance (Manhattan heuristic). "
                + "Finds the cheapest path while exploring far fewer cells.";
    }

    @Override
    protected int priority(Position p, int costFromStart, Grid grid) {
        return costFromStart + p.manhattanDistanceTo(grid.getEnd());
    }
}
