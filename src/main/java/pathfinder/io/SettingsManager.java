package pathfinder.io;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pattern: Singleton.
 * <p>
 * Stores the user's preferences (speed, algorithm, grid size, last folder) in
 * {@code data/settings.properties}. There must be exactly ONE settings object:
 * if two parts of the program had their own copies, the one saved last would
 * silently overwrite the other's changes. The private constructor and
 * {@link #getInstance()} guarantee a single shared instance.
 */
public final class SettingsManager {

    private static final Logger LOGGER = Logger.getLogger(SettingsManager.class.getName());

    public static final String KEY_SPEED = "animation.speed";
    public static final String KEY_ALGORITHM = "algorithm";
    public static final String KEY_ROWS = "grid.rows";
    public static final String KEY_COLS = "grid.cols";
    public static final String KEY_LAST_DIRECTORY = "files.lastDirectory";

    private static SettingsManager instance;

    private final Path file;
    // Properties: a Map<String, String> that can read/write itself in the .properties format.
    private final Properties properties = new Properties();

    private SettingsManager(Path file) {
        this.file = file;
        load();
    }

    /** Returns the one shared instance, creating it (and loading the file) on first use. */
    public static synchronized SettingsManager getInstance() {
        if (instance == null) {
            instance = new SettingsManager(AppPaths.SETTINGS);
        }
        return instance;
    }

    /** Loads the file. A missing or broken file just means "use the defaults"; the app still starts. */
    private void load() {
        if (!Files.exists(file)) {
            LOGGER.info("No settings file yet (first launch), using defaults");
            return;
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Could not read settings, using defaults", e);
        } catch (IllegalArgumentException e) {
            // Properties.load throws this for malformed \\uXXXX escapes in a corrupted file
            LOGGER.log(Level.WARNING, "Settings file is corrupted, using defaults", e);
            properties.clear();
        }
    }

    /** Writes the settings to disk. */
    public void save() throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            properties.store(writer, "Pathfinding Visualizer settings");
        }
    }

    /**
     * Reads a whole number. Missing, non-numeric or out-of-range values give the
     * default instead of crashing (someone might have edited the file by hand).
     */
    public int getInt(String key, int defaultValue, int min, int max) {
        String value = properties.getProperty(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            int number = Integer.parseInt(value.trim());
            if (number < min || number > max) {
                LOGGER.warning("Setting " + key + "=" + number + " is out of range, using " + defaultValue);
                return defaultValue;
            }
            return number;
        } catch (NumberFormatException e) {
            LOGGER.warning("Setting " + key + "='" + value + "' is not a number, using " + defaultValue);
            return defaultValue;
        }
    }

    public String getString(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public void setInt(String key, int value) {
        properties.setProperty(key, Integer.toString(value));
    }

    public void setString(String key, String value) {
        properties.setProperty(key, value);
    }
}
