package pathfinder.generator;

import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Recursive backtracker (randomised depth-first search): walk to a random
 * unvisited neighbour room, carving as you go; at a dead end, step back until a
 * room with unvisited neighbours is found. Produces long, winding corridors.
 */
public class BacktrackerGenerator extends CorridorMazeGenerator {

    @Override
    public String getName() {
        return "Recursive backtracker";
    }

    @Override
    protected void carvePassages(Grid grid, Position start, Random random) {
        // HashSet of visited rooms (we can't use the cell type: the end cell is already empty).
        Set<Position> visited = new HashSet<>();
        // Deque as a stack holding the current walk. An explicit stack instead of
        // real recursion, so a 100x100 maze can't cause a StackOverflowError.
        Deque<Position> stack = new ArrayDeque<>();
        visited.add(start);
        stack.push(start);

        while (!stack.isEmpty()) {
            Position current = stack.peek();
            List<Position> options = new ArrayList<>();
            for (Position next : neighbourRooms(grid, current)) {
                if (!visited.contains(next)) {
                    options.add(next);
                }
            }
            if (options.isEmpty()) {
                stack.pop();   // dead end: backtrack
                continue;
            }
            Position next = options.get(random.nextInt(options.size()));
            carve(grid, current, next);
            visited.add(next);
            stack.push(next);
        }
    }

    @Override
    public String toString() {
        return getName();   // shown in the combo box
    }
}
