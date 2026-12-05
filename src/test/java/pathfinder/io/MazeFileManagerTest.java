package pathfinder.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pathfinder.exceptions.InvalidMazeFormatException;
import pathfinder.model.CellType;
import pathfinder.model.Grid;
import pathfinder.model.Position;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MazeFileManagerTest {

    @TempDir
    Path tempDir;

    private Path write(String content) throws IOException {
        Path file = tempDir.resolve("test.maze");
        Files.writeString(file, content);
        return file;
    }

    @Test
    void saveThenLoadGivesTheSameMaze() throws Exception {
        Grid grid = new Grid(6, 8);
        grid.setCell(new Position(0, 0), CellType.WALL);
        grid.setCell(new Position(5, 7), CellType.MUD);
        Path file = tempDir.resolve("round-trip.maze");

        MazeFileManager.save(grid, file);
        Grid loaded = MazeFileManager.load(file);

        assertEquals(grid.getRows(), loaded.getRows());
        assertEquals(grid.getCols(), loaded.getCols());
        assertEquals(grid.getStart(), loaded.getStart());
        assertEquals(grid.getEnd(), loaded.getEnd());
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                Position p = new Position(r, c);
                assertEquals(grid.getCell(p), loaded.getCell(p));
            }
        }
    }

    @Test
    void missingFileThrowsNoSuchFileException() {
        assertThrows(NoSuchFileException.class, () -> MazeFileManager.load(tempDir.resolve("nope.maze")));
    }

    @Test
    void emptyFileIsRejected() throws Exception {
        Path file = write("");
        assertThrows(InvalidMazeFormatException.class, () -> MazeFileManager.load(file));
    }

    @Test
    void badNumberReportsTheLine() throws Exception {
        Path file = write("size five 5\nstart 0 0\nend 4 4\n");
        InvalidMazeFormatException e = assertThrows(InvalidMazeFormatException.class,
                () -> MazeFileManager.load(file));
        assertEquals(1, e.getLineNumber());
    }

    @Test
    void unknownSymbolIsRejected() throws Exception {
        Path file = write("size 5 5\nstart 0 0\nend 4 4\n.....\n..X..\n.....\n.....\n.....\n");
        InvalidMazeFormatException e = assertThrows(InvalidMazeFormatException.class,
                () -> MazeFileManager.load(file));
        assertEquals(5, e.getLineNumber());
    }

    @Test
    void wrongRowCountAndSizeAreRejected() throws Exception {
        Path tooFewRows = write("size 5 5\nstart 0 0\nend 4 4\n.....\n");
        assertThrows(InvalidMazeFormatException.class, () -> MazeFileManager.load(tooFewRows));

        Path tooBig = write("size 500 5\nstart 0 0\nend 4 4\n");
        assertThrows(InvalidMazeFormatException.class, () -> MazeFileManager.load(tooBig));
    }
}
