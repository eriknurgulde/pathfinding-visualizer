package pathfinder.io;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Every file location the program uses, in one place.
 * <p>
 * All paths are RELATIVE to the folder the program is started from (the project
 * folder in IntelliJ), so the app works on any computer. No "C:\Users\..." paths.
 */
public final class AppPaths {

    public static final Path DATA_DIR = Paths.get("data");
    public static final Path MAZES_DIR = DATA_DIR.resolve("mazes");
    public static final Path AUTOSAVE = DATA_DIR.resolve("autosave.maze");
    public static final Path AUTOSAVE_BACKUP = DATA_DIR.resolve("autosave.maze.bak");
    public static final Path SETTINGS = DATA_DIR.resolve("settings.properties");
    public static final Path LOG_FILE = DATA_DIR.resolve("app.log");
    public static final Path HISTORY = DATA_DIR.resolve("history.csv");

    private AppPaths() {
    }
}
