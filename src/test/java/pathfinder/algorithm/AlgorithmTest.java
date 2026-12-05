package pathfinder.algorithm;

import org.junit.jupiter.api.Test;
import pathfinder.exceptions.NoPathFoundException;
import pathfinder.model.CellType;
import pathfinder.model.Grid;
import pathfinder.model.Position;
import pathfinder.model.SearchResult;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlgorithmTest {

    private static SearchResult run(String name, Grid grid) throws Exception {
        return AlgorithmFactory.create(name).search(grid, SearchObserver.NONE);
    }

    @Test
    void everyAlgorithmFindsAValidPathOnAnEmptyGrid() throws Exception {
        Grid grid = new Grid(10, 10);
        for (String name : AlgorithmFactory.getNames()) {
            SearchResult result = run(name, grid);
            assertEquals(grid.getStart(), result.path().get(0), name);
            assertEquals(grid.getEnd(), result.path().get(result.path().size() - 1), name);
            // every step moves exactly one cell
            for (int i = 1; i < result.path().size(); i++) {
                assertEquals(1, result.path().get(i - 1).manhattanDistanceTo(result.path().get(i)), name);
            }
        }
    }

    @Test
    void shortestPathAlgorithmsFindTheShortestPath() throws Exception {
        Grid grid = new Grid(10, 10);
        int expected = grid.getStart().manhattanDistanceTo(grid.getEnd());
        for (String name : new String[]{"Breadth-First Search", "Dijkstra", "A*"}) {
            assertEquals(expected, run(name, grid).pathLength(), name);
        }
    }

    @Test
    void dijkstraAndAStarAvoidMudButBfsDoesNot() throws Exception {
        Grid grid = new Grid(7, 7);
        grid.setStart(new Position(3, 0));
        grid.setEnd(new Position(3, 6));
        // a 3-wide band of mud with a free gap at the top:
        // straight through = 6 steps, cost 18; around through the gap = 12 steps, cost 12
        for (int r = 1; r < 7; r++) {
            for (int c = 2; c <= 4; c++) {
                grid.setCell(new Position(r, c), CellType.MUD);
            }
        }
        SearchResult bfs = run("Breadth-First Search", grid);
        SearchResult dijkstra = run("Dijkstra", grid);
        SearchResult aStar = run("A*", grid);

        assertTrue(dijkstra.pathCost() < bfs.pathCost());
        assertEquals(dijkstra.pathCost(), aStar.pathCost());
        assertTrue(aStar.visitedCount() <= dijkstra.visitedCount());
    }

    @Test
    void blockedEndThrowsNoPathFoundException() {
        Grid grid = new Grid(7, 7);
        Position end = grid.getEnd();
        for (Position wall : grid.getNeighbors(end)) {
            grid.setCell(wall, CellType.WALL);
        }
        for (String name : AlgorithmFactory.getNames()) {
            assertThrows(NoPathFoundException.class, () -> run(name, grid), name);
        }
    }

    @Test
    void factoryRejectsUnknownNames() {
        assertThrows(IllegalArgumentException.class, () -> AlgorithmFactory.create("Teleport"));
        assertFalse(AlgorithmFactory.getNames().isEmpty());
    }
}
