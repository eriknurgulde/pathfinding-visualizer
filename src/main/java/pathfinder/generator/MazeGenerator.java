package pathfinder.generator;

import pathfinder.model.Grid;

import java.util.List;
import java.util.Random;

/**
 * Pattern: Strategy.
 * <p>
 * Different ways of filling a grid with walls. The controller just calls
 * {@link #generate} on whichever generator the user picked.
 */
public interface MazeGenerator {

    String getName();

    /**
     * Overwrites the grid with a new maze. The grid's size stays the same.
     *
     * @param random source of randomness (a fixed seed makes tests repeatable)
     */
    void generate(Grid grid, Random random);

    /** All available generators, in display order. They keep no state, so they can be shared. */
    static List<MazeGenerator> all() {
        return List.of(new BacktrackerGenerator(), new PrimGenerator(), new RandomObstaclesGenerator());
    }
}
