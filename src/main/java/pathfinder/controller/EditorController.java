package pathfinder.controller;

import pathfinder.model.CellType;
import pathfinder.model.Grid;
import pathfinder.model.Position;
import pathfinder.view.GridPanel;
import pathfinder.view.StatusBar;

import javax.swing.SwingUtilities;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * The Controller for editing the maze with the mouse.
 * <p>
 * It turns raw mouse events from {@link GridPanel} into changes on the {@link Grid}.
 * The view only draws and the model only stores data; the decision "what does a
 * click mean?" lives here. That separation is the point of MVC.
 */
public class EditorController extends MouseAdapter {

    private final Grid grid;
    private final GridPanel view;
    private final StatusBar statusBar;
    private EditTool currentTool = EditTool.WALL;
    private boolean enabled = true;

    public EditorController(Grid grid, GridPanel view, StatusBar statusBar) {
        this.grid = grid;
        this.view = view;
        this.statusBar = statusBar;
        view.addMouseListener(this);        // clicks
        view.addMouseMotionListener(this);  // dragging and hovering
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

    public void clearGrid() {
        if (enabled) {
            grid.clear();
            statusBar.showMessage("Grid cleared");
        }
    }

    // ---------------------------------------------------------------- mouse events

    @Override
    public void mousePressed(MouseEvent e) {
        applyToolAt(e);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        applyToolAt(e);
        updateHover(e);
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

    private void applyToolAt(MouseEvent e) {
        if (!enabled) {
            return;
        }
        Position p = view.cellAt(e.getPoint());
        if (p == null) {
            return;   // clicked in the margin outside the grid
        }
        // Right mouse button always erases, whatever tool is selected.
        EditTool tool = SwingUtilities.isRightMouseButton(e) ? EditTool.ERASE : currentTool;
        switch (tool) {
            case WALL -> grid.setCell(p, CellType.WALL);
            case MUD -> grid.setCell(p, CellType.MUD);
            case ERASE -> grid.setCell(p, CellType.EMPTY);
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
