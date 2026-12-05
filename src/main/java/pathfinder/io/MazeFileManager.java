package pathfinder.io;

import pathfinder.exceptions.InvalidGridSizeException;
import pathfinder.exceptions.InvalidMazeFormatException;
import pathfinder.model.CellType;
import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes mazes in a simple text format:
 * <pre>
 * # Pathfinding Visualizer maze      (comment)
 * size 5 7                           (rows cols)
 * start 2 1                          (row col)
 * end 2 5
 * #######                            (one line per row: . empty, ~ mud, # wall)
 * #.....#
 * </pre>
 * Because '#' is also the wall symbol, only lines BEFORE the "size" line count
 * as comments. A plain text format was chosen so the files can be opened,
 * read and even broken on purpose in Notepad during the demo.
 */
public final class MazeFileManager {

    public static final String EXTENSION = "maze";
    private static final String HEADER_COMMENT = "# Pathfinding Visualizer maze";

    /** One non-blank line of the file together with its real line number (for error messages). */
    private record Line(int number, String text) {
    }

    private MazeFileManager() {
    }

    // ---------------------------------------------------------------- writing

    /**
     * Writes the grid to a file, creating parent folders if needed.
     *
     * @throws IOException if the file can't be written (no permission, disk full...)
     */
    public static void save(Grid grid, Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        // try-with-resources: the writer is closed (and flushed) even if write() throws.
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(HEADER_COMMENT);
            writer.newLine();
            writer.write("size " + grid.getRows() + " " + grid.getCols());
            writer.newLine();
            writer.write("start " + grid.getStart().row() + " " + grid.getStart().col());
            writer.newLine();
            writer.write("end " + grid.getEnd().row() + " " + grid.getEnd().col());
            writer.newLine();
            for (int r = 0; r < grid.getRows(); r++) {
                StringBuilder row = new StringBuilder(grid.getCols());
                for (int c = 0; c < grid.getCols(); c++) {
                    row.append(grid.getCell(new Position(r, c)).getSymbol());
                }
                writer.write(row.toString());
                writer.newLine();
            }
        }
    }

    // ---------------------------------------------------------------- reading

    /**
     * Reads a maze file.
     *
     * @throws java.nio.file.NoSuchFileException     if the file doesn't exist
     * @throws java.nio.file.AccessDeniedException   if there is no permission to read it
     * @throws IOException                           for other read errors
     * @throws InvalidMazeFormatException            if the content is not a valid maze
     */
    public static Grid load(Path file) throws IOException, InvalidMazeFormatException {
        List<Line> lines = readLines(file);
        if (lines.isEmpty()) {
            throw new InvalidMazeFormatException("The file is empty", 0);
        }
        if (lines.size() < 3) {
            throw new InvalidMazeFormatException("The file must start with 'size', 'start' and 'end' lines", 0);
        }

        int[] size = parsePair(lines.get(0), "size");
        Grid grid;
        try {
            grid = new Grid(size[0], size[1]);
        } catch (InvalidGridSizeException e) {
            throw new InvalidMazeFormatException(e.getMessage(), lines.get(0).number(), e);
        }

        Position start = toPosition(parsePair(lines.get(1), "start"));
        Position end = toPosition(parsePair(lines.get(2), "end"));
        try {
            grid.setEndpoints(start, end);
        } catch (IllegalArgumentException e) {
            throw new InvalidMazeFormatException("Start/end must be different cells inside the grid",
                    lines.get(1).number(), e);
        }

        List<Line> rows = lines.subList(3, lines.size());
        if (rows.size() != grid.getRows()) {
            throw new InvalidMazeFormatException("Expected " + grid.getRows() + " rows of cells but found "
                    + rows.size(), lines.get(lines.size() - 1).number());
        }
        for (int r = 0; r < rows.size(); r++) {
            parseRow(grid, r, rows.get(r));
        }
        return grid;
    }

    /** Reads every line that isn't blank and isn't a comment before the header. */
    private static List<Line> readLines(Path file) throws IOException {
        List<Line> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String text;
            int number = 0;
            while ((text = reader.readLine()) != null) {
                number++;
                String trimmed = text.strip();
                boolean headerComment = lines.isEmpty() && trimmed.startsWith("#");
                if (!trimmed.isEmpty() && !headerComment) {
                    lines.add(new Line(number, trimmed));
                }
            }
        }
        return lines;
    }

    /** Parses a line like "size 25 40" into {25, 40}. */
    private static int[] parsePair(Line line, String keyword) throws InvalidMazeFormatException {
        String[] parts = line.text().split("\\s+");
        if (parts.length != 3 || !parts[0].equals(keyword)) {
            throw new InvalidMazeFormatException("Expected '" + keyword + " <number> <number>' but found '"
                    + line.text() + "'", line.number());
        }
        try {
            return new int[]{Integer.parseInt(parts[1]), Integer.parseInt(parts[2])};
        } catch (NumberFormatException e) {
            throw new InvalidMazeFormatException("'" + keyword + "' needs two whole numbers, found '"
                    + line.text() + "'", line.number(), e);
        }
    }

    private static Position toPosition(int[] pair) {
        return new Position(pair[0], pair[1]);
    }

    private static void parseRow(Grid grid, int row, Line line) throws InvalidMazeFormatException {
        String text = line.text();
        if (text.length() != grid.getCols()) {
            throw new InvalidMazeFormatException("Expected " + grid.getCols() + " cells but found "
                    + text.length(), line.number());
        }
        for (int col = 0; col < text.length(); col++) {
            CellType type;
            try {
                type = CellType.fromSymbol(text.charAt(col));
            } catch (IllegalArgumentException e) {
                throw new InvalidMazeFormatException(e.getMessage() + " in column " + (col + 1),
                        line.number(), e);
            }
            Position p = new Position(row, col);
            boolean isEndpoint = p.equals(grid.getStart()) || p.equals(grid.getEnd());
            if (isEndpoint && type != CellType.EMPTY) {
                throw new InvalidMazeFormatException("The start/end cell " + p + " must be empty ('.')",
                        line.number());
            }
            grid.setCell(p, type);
        }
    }
}
