package pathfinder.controller;

import pathfinder.command.CommandHistory;
import pathfinder.command.PaintStrokeCommand;
import pathfinder.command.SnapshotCommand;
import pathfinder.generator.MazeGenerator;
import pathfinder.model.CellType;
import pathfinder.model.Grid;
import pathfinder.model.Position;
import pathfinder.view.GridPanel;
import pathfinder.view.StatusBar;

import javax.swing.SwingUtilities;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Random;

/**
 * The Controller for editing the maze.
 * <p>
 * It turns raw mouse events from {@link GridPanel} into changes on the {@link Grid}.
 * The view only draws and the model only stores data; the decision "what does a
 * click mean?" lives here. That separation is the point of MVC.
 * <p>
 * Every change goes through the {@link CommandHistory}, so it can be undone.
 */
public class EditorController extends MouseAdapter {

    private final Grid grid;
    private final GridPanel view;
    private final StatusBar statusBar;
    private final CommandHistory history = new CommandHistory();
    private final Random random = new Random();

    private EditTool currentTool = EditTool.WALL;
    private boolean enabled = true;

    // State of the mouse drag in progress (null when the mouse button is up).
    private PaintStrokeCommand currentStroke;
    private Grid gridBeforeMove;
    private EditTool dragTool;

    public EditorController(Grid grid, GridPanel view, StatusBar statusBar) {
        this.grid = grid;
        this.view = view;
        this.statusBar = statusBar;
        view.addMouseListener(this);        // clicks
        view.addMouseMotionListener(this);  // dragging and hovering
    }

    public CommandHistory getHistory() {
        return history;
    }

    public EditTool getCurrentTool() {
        return currentTool;
    }

    public void setCurrentTool(EditTool tool) {
        currentTool = tool;
        statusBar.showMessage("Tool: " + tool.getLabel());
    }

    /** Editing is switched off while an algorithm is running. */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    // ---------------------------------------------------------------- whole-grid actions

    public void clearGrid() {
        if (!enabled) {
            return;
        }
        Grid after = grid.copy();
        after.clear();
        history.execute(new SnapshotCommand(grid, grid.copy(), after, "Clear grid"));
        statusBar.showMessage("Grid cleared (Ctrl+Z to undo)");
    }

    /** Generates the maze on a copy first, then applies it as one undoable step. */
    public void generateMaze(MazeGenerator generator) {
        if (!enabled) {
            return;
        }
        Grid after = grid.copy();
        generator.generate(after, random);
        history.execute(new SnapshotCommand(grid, grid.copy(), after, "Generate maze"));
        statusBar.showMessage("Generated a maze with " + generator.getName());
    }

    /**
     * Replaces the whole maze (used when a file is loaded), as one undoable step.
     */
    public void replaceGrid(Grid newGrid, String description) {
        history.execute(new SnapshotCommand(grid, grid.copy(), newGrid.copy(), description));
    }

    public void undo() {
        if (enabled) {
            String name = history.undo();
            statusBar.showMessage(name == null ? "Nothing to undo" : "Undid: " + name);
        }
    }

    public void redo() {
        if (enabled) {
            String name = history.redo();
            statusBar.showMessage(name == null ? "Nothing to redo" : "Redid: " + name);
        }
    }

    // ---------------------------------------------------------------- mouse events

    @Override
    public void mousePressed(MouseEvent e) {
        if (!enabled) {
            return;
        }
        Position p = view.cellAt(e.getPoint());
        if (p == null) {
            return;   // clicked in the margin outside the grid
        }
        // Right mouse button always erases, whatever tool is selected.
        dragTool = SwingUtilities.isRightMouseButton(e) ? EditTool.ERASE : currentTool;
        switch (dragTool) {
            case WALL -> currentStroke = new PaintStrokeCommand(grid, CellType.WALL);
            case MUD -> currentStroke = new PaintStrokeCommand(grid, CellType.MUD);
            case ERASE -> currentStroke = new PaintStrokeCommand(grid, CellType.EMPTY);
            case START, END -> gridBeforeMove = grid.copy();
        }
        applyAt(p);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        updateHover(e);
        // Only painting tools work while dragging. Start/end move on click only;
        // otherwise dragging them would erase every wall on the way.
        if (enabled && currentStroke != null) {
            Position p = view.cellAt(e.getPoint());
            if (p != null) {
                currentStroke.paint(p);
            }
        }
    }

    /** The stroke is finished: store it in the history as one undo step. */
    @Override
    public void mouseReleased(MouseEvent e) {
        if (currentStroke != null && !currentStroke.isEmpty()) {
            history.record(currentStroke);
        }
        if (gridBeforeMove != null && endpointsMoved(gridBeforeMove)) {
            String name = dragTool == EditTool.START ? "Move start" : "Move end";
            history.record(new SnapshotCommand(grid, gridBeforeMove, grid.copy(), name));
        }
        currentStroke = null;
        gridBeforeMove = null;
        dragTool = null;
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        updateHover(e);
    }

    @Override
    public void mouseExited(MouseEvent e) {
        view.setHovered(null);
        statusBar.showCellInfo("");
    }

    private void applyAt(Position p) {
        switch (dragTool) {
            case WALL, MUD, ERASE -> currentStroke.paint(p);
            case START -> {
                if (!grid.setStart(p)) {
                    statusBar.showError("Start and end can't be on the same cell");
                }
            }
            case END -> {
                if (!grid.setEnd(p)) {
                    statusBar.showError("Start and end can't be on the same cell");
                }
            }
        }
    }

    private boolean endpointsMoved(Grid before) {
        return !before.getStart().equals(grid.getStart()) || !before.getEnd().equals(grid.getEnd());
    }

    private void updateHover(MouseEvent e) {
        Position p = view.cellAt(e.getPoint());
        view.setHovered(p);
        if (p == null) {
            statusBar.showCellInfo("");
        } else {
            statusBar.showCellInfo("Cell " + p + "  " + grid.getCell(p));
        }
    }
}
