package pathfinder.generator;

import org.junit.jupiter.api.Test;
import pathfinder.algorithm.BfsSearch;
import pathfinder.algorithm.SearchObserver;
import pathfinder.model.Grid;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MazeGeneratorTest {

    @Test
    void corridorMazesAlwaysHaveAPath() {
        for (MazeGenerator generator : new MazeGenerator[]{new BacktrackerGenerator(), new PrimGenerator()}) {
            for (int seed = 0; seed < 20; seed++) {
                Grid grid = new Grid(25, 40);
                generator.generate(grid, new Random(seed));
                assertDoesNotThrow(() -> new BfsSearch().search(grid, SearchObserver.NONE),
                        generator.getName() + " seed " + seed);
            }
        }
    }

    @Test
    void generatingKeepsTheGridSize() {
        Grid grid = new Grid(17, 30);
        for (MazeGenerator generator : MazeGenerator.all()) {
            generator.generate(grid, new Random(1));
            assertEquals(17, grid.getRows());
            assertEquals(30, grid.getCols());
        }
    }
}
