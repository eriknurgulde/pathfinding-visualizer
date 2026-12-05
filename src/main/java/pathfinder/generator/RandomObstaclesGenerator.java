package pathfinder.generator;

import pathfinder.model.CellType;
import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.util.Random;

/**
 * Scatters random walls and mud over an open field. Unlike the corridor mazes,
 * this does NOT guarantee a path exists, which is a handy way to demonstrate
 * {@code NoPathFoundException}.
 */
public class RandomObstaclesGenerator implements MazeGenerator {

    private static final double WALL_CHANCE = 0.28;
    private static final double MUD_CHANCE = 0.12;

    @Override
    public String getName() {
        return "Random obstacles";
    }

    @Override
    public void generate(Grid grid, Random random) {
        grid.clear();
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                double roll = random.nextDouble();
                if (roll < WALL_CHANCE) {
                    grid.setCell(new Position(r, c), CellType.WALL);
                } else if (roll < WALL_CHANCE + MUD_CHANCE) {
                    grid.setCell(new Position(r, c), CellType.MUD);
                }
            }
        }
    }

    @Override
    public String toString() {
        return getName();
    }
}
