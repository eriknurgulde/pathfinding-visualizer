package pathfinder.io;

import pathfinder.model.RunRecord;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/** Reads and appends the run history CSV file. Bad lines are skipped and logged, never fatal. */
public class HistoryManager {

    private static final Logger LOGGER = Logger.getLogger(HistoryManager.class.getName());

    private final Path file;

    public HistoryManager() {
        this(AppPaths.HISTORY);
    }

    /** The path is a parameter so tests can use a temporary file. */
    public HistoryManager(Path file) {
        this.file = file;
    }

    /** Appends one record; writes the header first if the file is new. */
    public void append(RunRecord record) throws IOException {
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        boolean isNew = !Files.exists(file);
        try (BufferedWriter out = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (isNew) {
                out.write(RunRecord.HEADER);
                out.newLine();
            }
            out.write(record.toCsvLine());
            out.newLine();
        }
    }

    /** Loads every valid record. A missing file is an empty history. */
    public List<RunRecord> load() throws IOException {
        List<RunRecord> records = new ArrayList<>();
        if (!Files.exists(file)) {
            return records;
        }
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNo = 0;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.isBlank() || line.equals(RunRecord.HEADER)) {
                    continue;
                }
                try {
                    records.add(RunRecord.fromCsvLine(line));
                } catch (IllegalArgumentException e) {
                    LOGGER.warning("history line " + lineNo + " skipped: " + e.getMessage());
                }
            }
        }
        return records;
    }

    /** Deletes the history file. */
    public void clear() throws IOException {
        Files.deleteIfExists(file);
    }
}
