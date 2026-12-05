package pathfinder.generator;

import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Randomised Prim's algorithm: the maze grows outwards from the start. At every
 * step, a random edge from the maze to a new room is picked and carved.
 * Produces many short dead ends.
 */
public class PrimGenerator extends CorridorMazeGenerator {

    /** A possible connection: carve from {@code from} (already in the maze) to {@code room}. */
    private record Edge(Position from, Position room) {
    }

    @Override
    public String getName() {
        return "Prim's algorithm";
    }

    @Override
    protected void carvePassages(Grid grid, Position start, Random random) {
        Set<Position> inMaze = new HashSet<>();
        // ArrayList: we need to take a RANDOM element; removing it by swapping with
        // the last element makes each removal O(1).
        List<Edge> edges = new ArrayList<>();
        inMaze.add(start);
        addEdges(grid, start, inMaze, edges);

        while (!edges.isEmpty()) {
            int i = random.nextInt(edges.size());
            Edge edge = edges.get(i);
            edges.set(i, edges.get(edges.size() - 1));
            edges.remove(edges.size() - 1);

            if (inMaze.add(edge.room())) {   // add() returns false if the room was already connected
                carve(grid, edge.from(), edge.room());
                addEdges(grid, edge.room(), inMaze, edges);
            }
        }
    }

    private static void addEdges(Grid grid, Position room, Set<Position> inMaze, List<Edge> edges) {
        for (Position next : neighbourRooms(grid, room)) {
            if (!inMaze.contains(next)) {
                edges.add(new Edge(room, next));
            }
        }
    }

    @Override
    public String toString() {
        return getName();
    }
}
