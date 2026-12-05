package pathfinder.command;

import pathfinder.model.Grid;

/**
 * A change to the whole maze (clear, generate, load a file, move start/end),
 * stored as a copy of the grid before and after. Undo/redo simply restores one
 * of the two copies.
 */
public class SnapshotCommand implements Command {

    private final Grid grid;
    private final Grid before;
    private final Grid after;
    private final String name;

    /**
     * @param before a copy of the grid before the change ({@link Grid#copy()})
     * @param after  a copy of the grid after the change
     */
    public SnapshotCommand(Grid grid, Grid before, Grid after, String name) {
        this.grid = grid;
        this.before = before;
        this.after = after;
        this.name = name;
    }

    @Override
    public void execute() {
        grid.restore(after);
    }

    @Override
    public void undo() {
        grid.restore(before);
    }

    @Override
    public String getName() {
        return name;
    }
}
