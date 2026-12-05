package pathfinder.view;

import pathfinder.model.Grid;
import pathfinder.model.GridListener;
import pathfinder.model.Position;
import pathfinder.model.SearchStep;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Draws the grid with custom painting ({@link #paintComponent(Graphics)}).
 * <p>
 * It is an Observer of the {@link Grid}: whenever the grid changes,
 * {@link #gridChanged(Grid)} asks Swing to repaint. The panel never changes the
 * grid itself; mouse input is handled by {@code EditorController}.
 */
public class GridPanel extends JPanel implements GridListener {

    private static final Color EMPTY_COLOR = Color.WHITE;
    private static final Color WALL_COLOR = new Color(0x2B2D42);
    private static final Color MUD_COLOR = new Color(0xB08968);
    private static final Color START_COLOR = new Color(0x2A9D8F);
    private static final Color END_COLOR = new Color(0xE63946);
    private static final Color LINE_COLOR = new Color(0xDDDDDD);
    private static final Color HOVER_COLOR = new Color(0x3A86FF);
    // Search overlay colours are semi-transparent so mud stays visible underneath.
    private static final Color VISITED_COLOR = new Color(0x48, 0xCA, 0xE4, 150);
    private static final Color FRONTIER_COLOR = new Color(0x52, 0xB7, 0x88, 170);
    private static final Color PATH_COLOR = new Color(0xFF, 0xC3, 0x00, 220);

    private Grid grid;
    private Position hovered;

    // HashSet: painting asks "is this cell visited?" for every cell, many times per second.
    private final Set<Position> visitedCells = new HashSet<>();
    private final Set<Position> frontierCells = new HashSet<>();
    private List<Position> path = List.of();

    public GridPanel(Grid grid) {
        setPreferredSize(new Dimension(900, 600));
        setBackground(new Color(0xF1F3F5));
        setGrid(grid);
    }

    /** Switches to another grid object (used later when a maze is loaded from a file). */
    public void setGrid(Grid newGrid) {
        if (grid != null) {
            grid.removeListener(this);
        }
        grid = newGrid;
        grid.addListener(this);
        repaint();
    }

    /** Editing the maze makes the old search result meaningless, so it is cleared. */
    @Override
    public void gridChanged(Grid changed) {
        clearSearch();
    }

    // ---------------------------------------------------------------- search overlay

    /** Shows one animation step coming from the running search. */
    public void applyStep(SearchStep step) {
        switch (step.type()) {
            case FRONTIER -> frontierCells.add(step.position());
            case VISITED -> {
                frontierCells.remove(step.position());
                visitedCells.add(step.position());
            }
        }
        repaint();   // repaint() only schedules painting; Swing merges many calls into one
    }

    public void showPath(List<Position> newPath) {
        path = List.copyOf(newPath);
        repaint();
    }

    public void clearSearch() {
        visitedCells.clear();
        frontierCells.clear();
        path = List.of();
        repaint();
    }

    public void setHovered(Position p) {
        if (p == null ? hovered != null : !p.equals(hovered)) {
            hovered = p;
            repaint();
        }
    }

    // ---------------------------------------------------------------- geometry

    /** Size of one square cell in pixels, so the whole grid fits in the panel. */
    private int cellSize() {
        return Math.max(1, Math.min(getWidth() / grid.getCols(), getHeight() / grid.getRows()));
    }

    /** Left/top margins that centre the grid inside the panel. */
    private int offsetX() {
        return (getWidth() - cellSize() * grid.getCols()) / 2;
    }

    private int offsetY() {
        return (getHeight() - cellSize() * grid.getRows()) / 2;
    }

    /**
     * Converts a mouse location into a grid cell.
     *
     * @return the cell under the point, or null if the point is outside the grid
     */
    public Position cellAt(Point point) {
        int size = cellSize();
        int x = point.x - offsetX();
        int y = point.y - offsetY();
        if (x < 0 || y < 0) {
            return null;
        }
        Position p = new Position(y / size, x / size);
        return grid.isInBounds(p) ? p : null;
    }

    // ---------------------------------------------------------------- painting

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // paints the background
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int size = cellSize();
        int ox = offsetX();
        int oy = offsetY();

        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                Position p = new Position(r, c);
                int x = ox + c * size;
                int y = oy + r * size;
                g2.setColor(colorOf(p));
                g2.fillRect(x, y, size, size);
                if (visitedCells.contains(p)) {
                    g2.setColor(VISITED_COLOR);
                    g2.fillRect(x, y, size, size);
                } else if (frontierCells.contains(p)) {
                    g2.setColor(FRONTIER_COLOR);
                    g2.fillRect(x, y, size, size);
                }
            }
        }
        g2.setColor(PATH_COLOR);
        for (Position p : path) {
            g2.fillRect(ox + p.col() * size, oy + p.row() * size, size, size);
        }

        if (size >= 6) {
            drawGridLines(g2, size, ox, oy);
        }
        drawEndpoint(g2, grid.getStart(), START_COLOR, "S", size, ox, oy);
        drawEndpoint(g2, grid.getEnd(), END_COLOR, "E", size, ox, oy);

        if (hovered != null) {
            g2.setColor(HOVER_COLOR);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(ox + hovered.col() * size, oy + hovered.row() * size, size, size);
        }
        g2.dispose();
    }

    private Color colorOf(Position p) {
        return switch (grid.getCell(p)) {
            case EMPTY -> EMPTY_COLOR;
            case WALL -> WALL_COLOR;
            case MUD -> MUD_COLOR;
        };
    }

    private void drawGridLines(Graphics2D g2, int size, int ox, int oy) {
        g2.setColor(LINE_COLOR);
        int width = size * grid.getCols();
        int height = size * grid.getRows();
        for (int r = 0; r <= grid.getRows(); r++) {
            g2.drawLine(ox, oy + r * size, ox + width, oy + r * size);
        }
        for (int c = 0; c <= grid.getCols(); c++) {
            g2.drawLine(ox + c * size, oy, ox + c * size, oy + height);
        }
    }

    private void drawEndpoint(Graphics2D g2, Position p, Color color, String letter,
                              int size, int ox, int oy) {
        int x = ox + p.col() * size;
        int y = oy + p.row() * size;
        g2.setColor(color);
        g2.fillOval(x + 1, y + 1, size - 2, size - 2);
        if (size >= 14) {
            g2.setColor(Color.WHITE);
            g2.setFont(getFont().deriveFont(Font.BOLD, size * 0.6f));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (size - fm.stringWidth(letter)) / 2;
            int ty = y + (size - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(letter, tx, ty);
        }
    }
}
