package pathfinder.command;

import pathfinder.model.CellType;
import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One mouse stroke (press, drag, release) that paints cells with one type.
 * The user sees the cells change live while dragging; when the mouse is released
 * the finished stroke is stored in the history, so a single Ctrl+Z undoes the whole stroke.
 * <p>
 * It only stores the cells it touched, which is much smaller than a copy of the whole grid.
 */
public class PaintStrokeCommand implements Command {

    private final Grid grid;
    private final CellType newType;
    // LinkedHashMap: each touched cell -> its type BEFORE the stroke. putIfAbsent keeps the
    // first (original) value if the drag passes the same cell twice; insertion order keeps redo identical.
    private final Map<Position, CellType> originalTypes = new LinkedHashMap<>();

    public PaintStrokeCommand(Grid grid, CellType newType) {
        this.grid = grid;
        this.newType = newType;
    }

    /** Paints one cell during the drag and remembers what was there before. */
    public void paint(Position p) {
        CellType before = grid.getCell(p);
        if (grid.setCell(p, newType)) {
            originalTypes.putIfAbsent(p, before);
        }
    }

    /** True if the stroke didn't change anything (then it isn't worth an undo step). */
    public boolean isEmpty() {
        return originalTypes.isEmpty();
    }

    @Override
    public void execute() {
        for (Position p : originalTypes.keySet()) {
            grid.setCell(p, newType);
        }
    }

    @Override
    public void undo() {
        for (Map.Entry<Position, CellType> entry : originalTypes.entrySet()) {
            grid.setCell(entry.getKey(), entry.getValue());
        }
    }

    @Override
    public String getName() {
        return newType == CellType.EMPTY ? "Erase" : "Paint " + newType.name().toLowerCase();
    }
}
