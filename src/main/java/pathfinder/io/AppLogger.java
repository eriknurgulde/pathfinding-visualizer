package pathfinder.io;

import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Sends every log message of the program to {@code data/app.log} as well as the console.
 * Every class just uses {@code Logger.getLogger(...)}; this setup runs once at startup.
 */
public final class AppLogger {

    private AppLogger() {
    }

    public static void setup() {
        // date time LEVEL class: message (and the stack trace, if any)
        System.setProperty("java.util.logging.SimpleFormatter.format",
                "%1$tF %1$tT %4$s %3$s: %5$s%6$s%n");
        try {
            Files.createDirectories(AppPaths.DATA_DIR);
            // append = true: keep older entries; at most 1 MB in one file
            FileHandler fileHandler = new FileHandler(AppPaths.LOG_FILE.toString(), 1_000_000, 1, true);
            fileHandler.setFormatter(new SimpleFormatter());
            Logger.getLogger("").addHandler(fileHandler);   // "" = root logger, parent of all loggers
        } catch (IOException e) {
            // Not fatal: messages still go to the console.
            System.err.println("Could not open log file " + AppPaths.LOG_FILE + ": " + e.getMessage());
        }
    }
}
