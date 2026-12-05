package pathfinder.algorithm;

import pathfinder.model.Grid;
import pathfinder.model.Position;

/**
 * Dijkstra's algorithm: always explores the cell with the lowest total cost from
 * the start. Finds the cheapest path, so it walks around mud when that is cheaper.
 */
public class DijkstraSearch extends PriorityQueueSearch {

    @Override
    public String getName() {
        return "Dijkstra";
    }

    @Override
    public String getDescription() {
        return "Always explores the cheapest cell so far (priority queue). "
                + "Finds the cheapest path and avoids mud, but explores in all directions.";
    }

    @Override
    protected int priority(Position p, int costFromStart, Grid grid) {
        return costFromStart;
    }

    /** A cheaper route to an already discovered cell replaces the old one. */
    @Override
    protected boolean shouldUpdate(Integer oldCost, int newCost) {
        return oldCost == null || newCost < oldCost;
    }
}
