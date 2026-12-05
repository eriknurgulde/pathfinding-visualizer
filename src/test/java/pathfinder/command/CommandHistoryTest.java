package pathfinder.command;

import org.junit.jupiter.api.Test;
import pathfinder.model.CellType;
import pathfinder.model.Grid;
import pathfinder.model.Position;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandHistoryTest {

    private final Position a = new Position(0, 0);
    private final Position b = new Position(0, 1);

    @Test
    void undoAndRedoAPaintStroke() {
        Grid grid = new Grid(5, 5);
        CommandHistory history = new CommandHistory();
        PaintStrokeCommand stroke = new PaintStrokeCommand(grid, CellType.WALL);
        stroke.paint(a);
        stroke.paint(b);
        stroke.paint(a);   // passing the same cell twice must not break undo
        history.record(stroke);

        history.undo();
        assertEquals(CellType.EMPTY, grid.getCell(a));
        assertEquals(CellType.EMPTY, grid.getCell(b));

        history.redo();
        assertEquals(CellType.WALL, grid.getCell(a));
        assertEquals(CellType.WALL, grid.getCell(b));
    }

    @Test
    void newCommandClearsRedo() {
        Grid grid = new Grid(5, 5);
        CommandHistory history = new CommandHistory();
        Grid after = grid.copy();
        after.setCell(a, CellType.MUD);
        history.execute(new SnapshotCommand(grid, grid.copy(), after, "x"));
        history.undo();
        assertTrue(history.canRedo());

        PaintStrokeCommand stroke = new PaintStrokeCommand(grid, CellType.WALL);
        stroke.paint(b);
        history.record(stroke);
        assertFalse(history.canRedo());
        assertNull(history.redo());
    }

    @Test
    void snapshotUndoRestoresADifferentSize() {
        Grid grid = new Grid(5, 5);
        CommandHistory history = new CommandHistory();
        history.execute(new SnapshotCommand(grid, grid.copy(), new Grid(10, 12), "load"));
        assertEquals(12, grid.getCols());
        history.undo();
        assertEquals(5, grid.getCols());
    }
}
