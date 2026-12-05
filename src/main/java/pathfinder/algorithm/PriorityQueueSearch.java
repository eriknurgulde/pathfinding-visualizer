package pathfinder.algorithm;

import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.util.Comparator;
import java.util.PriorityQueue;

/**
 * Common base for the algorithms whose frontier is a priority queue
 * (Dijkstra, A*, Greedy). They differ only in how a cell's priority is computed,
 * which is the abstract method {@link #priority}.
 */
public abstract class PriorityQueueSearch extends AbstractSearch {

    /** A frontier entry: the cell, its priority, and its distance to the end (for tie-breaking). */
    private record Entry(Position position, int priority, int distanceToEnd) {
    }

    // Comparator: lowest priority first; on a tie prefer the cell closer to the end.
    private static final Comparator<Entry> ORDER = Comparator
            .comparingInt(Entry::priority)
            .thenComparingInt(Entry::distanceToEnd);

    // PriorityQueue: always hands back the cheapest entry in O(log n), which is
    // exactly what "explore the most promising cell next" needs.
    private PriorityQueue<Entry> frontier;

    /** Lower number = explored sooner. */
    protected abstract int priority(Position p, int costFromStart, Grid grid);

    @Override
    protected void resetFrontier() {
        frontier = new PriorityQueue<>(ORDER);
    }

    @Override
    protected void addToFrontier(Position p, int costFromStart, Grid grid) {
        int distance = p.manhattanDistanceTo(grid.getEnd());
        frontier.add(new Entry(p, priority(p, costFromStart, grid), distance));
    }

    @Override
    protected Position pollFrontier() {
        return frontier.poll().position();
    }

    @Override
    protected boolean isFrontierEmpty() {
        return frontier.isEmpty();
    }
}
