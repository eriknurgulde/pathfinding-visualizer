package pathfinder.generator;

import pathfinder.model.CellType;
import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Base class for "real" mazes made of 1-cell-wide corridors.
 * <p>
 * Pattern: Template Method. {@link #generate} is the fixed recipe:
 * <ol>
 *   <li>put start and end on "room" cells and fill everything with walls,</li>
 *   <li>carve the corridors (different in every subclass),</li>
 *   <li>knock out a few extra walls (so there is more than one route) and sprinkle mud.</li>
 * </ol>
 * Rooms are the cells whose row AND column are odd; the walls between them sit
 * on even coordinates. Carving from one room to a room 2 cells away removes the
 * wall in between.
 */
public abstract class CorridorMazeGenerator implements MazeGenerator {

    private static final double LOOP_CHANCE = 0.06;
    private static final double MUD_CHANCE = 0.08;

    @Override
    public final void generate(Grid grid, Random random) {
        Position start = new Position(1, 1);
        Position end = new Position(lastOdd(grid.getRows()), lastOdd(grid.getCols()));
        grid.setEndpoints(start, end);
        grid.fill(CellType.WALL);
        carvePassages(grid, start, random);
        addLoopsAndMud(grid, random);
    }

    /** Carves corridors so that every room is reachable from {@code start}. */
    protected abstract void carvePassages(Grid grid, Position start, Random random);

    /** Rooms 2 cells away (up, right, down, left) that are inside the outer wall. */
    protected static List<Position> neighbourRooms(Grid grid, Position room) {
        List<Position> result = new ArrayList<>(4);
        int[][] steps = {{-2, 0}, {0, 2}, {2, 0}, {0, -2}};
        for (int[] s : steps) {
            Position p = new Position(room.row() + s[0], room.col() + s[1]);
            if (p.row() >= 1 && p.row() <= grid.getRows() - 2 && p.col() >= 1 && p.col() <= grid.getCols() - 2) {
                result.add(p);
            }
        }
        return result;
    }

    /** Opens the target room and the wall between it and {@code from}. */
    protected static void carve(Grid grid, Position from, Position to) {
        Position between = new Position((from.row() + to.row()) / 2, (from.col() + to.col()) / 2);
        grid.setCell(between, CellType.EMPTY);
        grid.setCell(to, CellType.EMPTY);
    }

    /** Largest odd index that is not on the outer border (size 25 -> 23, size 40 -> 37). */
    private static int lastOdd(int size) {
        return (size - 2) % 2 == 1 ? size - 2 : size - 3;
    }

    private static void addLoopsAndMud(Grid grid, Random random) {
        for (int r = 1; r < grid.getRows() - 1; r++) {
            for (int c = 1; c < grid.getCols() - 1; c++) {
                Position p = new Position(r, c);
                boolean wallBetweenRooms = (r % 2 == 1) != (c % 2 == 1);   // exactly one coordinate odd
                if (grid.getCell(p) == CellType.WALL && wallBetweenRooms && random.nextDouble() < LOOP_CHANCE) {
                    grid.setCell(p, CellType.EMPTY);
                } else if (grid.getCell(p) == CellType.EMPTY && random.nextDouble() < MUD_CHANCE) {
                    grid.setCell(p, CellType.MUD);   // ignored for start/end by Grid.setCell
                }
            }
        }
    }
}
