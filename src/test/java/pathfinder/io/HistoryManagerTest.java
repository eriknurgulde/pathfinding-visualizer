package pathfinder.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pathfinder.model.RunRecord;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HistoryManagerTest {

    private static RunRecord sample(String name) {
        return new RunRecord(name, 20, 30, 120, 40, 55, 800, LocalDateTime.of(2026, 12, 5, 10, 0, 0));
    }

    @Test
    void csvLineRoundTrips() {
        RunRecord r = sample("A*");
        assertEquals(r, RunRecord.fromCsvLine(r.toCsvLine()));
    }

    @Test
    void badLineThrows() {
        assertThrows(IllegalArgumentException.class, () -> RunRecord.fromCsvLine("A*,1,2"));
        assertThrows(IllegalArgumentException.class, () -> RunRecord.fromCsvLine("A*,x,2,3,4,5,6,2026-12-05T10:00"));
    }

    @Test
    void appendThenLoad(@TempDir Path dir) throws IOException {
        HistoryManager m = new HistoryManager(dir.resolve("h.csv"));
        m.append(sample("BFS"));
        m.append(sample("DFS"));
        assertEquals(List.of(sample("BFS"), sample("DFS")), m.load());
    }

    @Test
    void loadSkipsBadLinesAndMissingFileIsEmpty(@TempDir Path dir) throws IOException {
        Path file = dir.resolve("h.csv");
        HistoryManager m = new HistoryManager(file);
        assertTrue(m.load().isEmpty());
        Files.writeString(file, RunRecord.HEADER + "\ngarbage\n" + sample("BFS").toCsvLine() + "\n");
        assertEquals(1, m.load().size());
    }
}
