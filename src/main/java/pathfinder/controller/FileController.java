package pathfinder.controller;

import pathfinder.exceptions.InvalidMazeFormatException;
import pathfinder.io.AppPaths;
import pathfinder.io.MazeFileManager;
import pathfinder.io.SettingsManager;
import pathfinder.model.Grid;
import pathfinder.view.NewGridDialog;
import pathfinder.view.StatusBar;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.File;
import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Everything to do with files from the user's point of view: New, Open, Save,
 * Save As, autosave on exit and restoring the last session on start.
 * <p>
 * The reading/writing itself is in {@link MazeFileManager}; this class picks the
 * file (JFileChooser), catches every kind of failure SEPARATELY and tells the
 * user what went wrong in plain words.
 */
public class FileController {

    private static final Logger LOGGER = Logger.getLogger(FileController.class.getName());
    private static final String APP_TITLE = "Pathfinding Visualizer";

    private final JFrame frame;
    private final Grid grid;
    private final EditorController editor;
    private final SimulationController simulation;
    private final StatusBar statusBar;
    private final SettingsManager settings = SettingsManager.getInstance();
    private final JFileChooser chooser = new JFileChooser();
    private Path currentFile;   // null until the maze is saved or opened

    public FileController(JFrame frame, Grid grid, EditorController editor,
                          SimulationController simulation, StatusBar statusBar) {
        this.frame = frame;
        this.grid = grid;
        this.editor = editor;
        this.simulation = simulation;
        this.statusBar = statusBar;
        chooser.setFileFilter(new FileNameExtensionFilter("Maze files (*.maze)", MazeFileManager.EXTENSION));
        updateTitle();
    }

    // ---------------------------------------------------------------- menu actions

    public void newGrid() {
        if (blockedBySearch()) {
            return;
        }
        int rows = settings.getInt(SettingsManager.KEY_ROWS, grid.getRows(), Grid.MIN_SIZE, Grid.MAX_SIZE);
        int cols = settings.getInt(SettingsManager.KEY_COLS, grid.getCols(), Grid.MIN_SIZE, Grid.MAX_SIZE);
        new NewGridDialog(frame, rows, cols).showDialog().ifPresent(newGrid -> {
            editor.replaceGrid(newGrid, "New grid");
            settings.setInt(SettingsManager.KEY_ROWS, newGrid.getRows());
            settings.setInt(SettingsManager.KEY_COLS, newGrid.getCols());
            currentFile = null;
            updateTitle();
            statusBar.showMessage("New " + newGrid.getRows() + " x " + newGrid.getCols() + " grid");
        });
    }

    public void open() {
        if (blockedBySearch()) {
            return;
        }
        chooser.setCurrentDirectory(startDirectory());
        if (chooser.showOpenDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;   // user cancelled
        }
        Path file = chooser.getSelectedFile().toPath();
        rememberDirectory(file);
        try {
            Grid loaded = MazeFileManager.load(file);
            editor.replaceGrid(loaded, "Open " + file.getFileName());
            currentFile = file;
            updateTitle();
            statusBar.showMessage("Opened " + file.getFileName());
        } catch (InvalidMazeFormatException e) {
            LOGGER.log(Level.WARNING, "Invalid maze file " + file, e);
            showError("Invalid maze file", "\"" + file.getFileName() + "\" is not a valid maze.\n\n" + e.getMessage());
        } catch (NoSuchFileException e) {
            showError("File not found", "The file \"" + file.getFileName() + "\" does not exist.");
        } catch (AccessDeniedException e) {
            showError("No permission", "You don't have permission to read \"" + file.getFileName() + "\".");
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not read " + file, e);
            showError("Could not open file", "Could not read \"" + file.getFileName() + "\":\n" + e.getMessage());
        }
    }

    public void save() {
        if (currentFile == null) {
            saveAs();
        } else {
            writeTo(currentFile);
        }
    }

    public void saveAs() {
        chooser.setCurrentDirectory(startDirectory());
        if (chooser.showSaveDialog(frame) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path file = withExtension(chooser.getSelectedFile());
        rememberDirectory(file);
        if (Files.exists(file)) {
            int answer = JOptionPane.showConfirmDialog(frame, "\"" + file.getFileName()
                    + "\" already exists. Replace it?", "Confirm overwrite", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        if (writeTo(file)) {
            currentFile = file;
            updateTitle();
        }
    }

    // ---------------------------------------------------------------- autosave

    /**
     * Saves the maze to data/autosave.maze when the app closes. The previous
     * autosave is first copied to a .bak file, so a failed write can't destroy it.
     *
     * @return true if saving worked
     */
    public boolean autosave() {
        try {
            if (Files.exists(AppPaths.AUTOSAVE)) {
                Files.copy(AppPaths.AUTOSAVE, AppPaths.AUTOSAVE_BACKUP, StandardCopyOption.REPLACE_EXISTING);
            }
            MazeFileManager.save(grid, AppPaths.AUTOSAVE);
            LOGGER.info("Autosaved to " + AppPaths.AUTOSAVE);
            return true;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Autosave failed", e);
            return false;
        }
    }

    /**
     * Restores the maze from the last session. First launch (no file) is normal
     * and silent. If the autosave is damaged, the backup is tried; if that fails
     * too, the user is told and the app simply starts with an empty grid.
     */
    public void restoreLastSession() {
        if (!Files.exists(AppPaths.AUTOSAVE)) {
            LOGGER.info("No autosave found (first launch)");
            return;
        }
        try {
            grid.restore(MazeFileManager.load(AppPaths.AUTOSAVE));
            statusBar.showMessage("Restored the maze from your last session");
        } catch (InvalidMazeFormatException | IOException e) {
            LOGGER.log(Level.WARNING, "Autosave could not be loaded, trying backup", e);
            restoreBackup(e.getMessage());
        }
    }

    private void restoreBackup(String reason) {
        try {
            grid.restore(MazeFileManager.load(AppPaths.AUTOSAVE_BACKUP));
            showWarning("Autosave damaged", "The last autosave could not be read (" + reason
                    + ").\nThe previous backup was restored instead.");
        } catch (InvalidMazeFormatException | IOException e) {
            LOGGER.log(Level.WARNING, "Backup could not be loaded either", e);
            showWarning("Autosave damaged", "The last autosave could not be read (" + reason
                    + ").\nStarting with an empty grid.");
        }
    }

    // ---------------------------------------------------------------- helpers

    private boolean writeTo(Path file) {
        try {
            MazeFileManager.save(grid, file);
            statusBar.showMessage("Saved " + file.getFileName());
            return true;
        } catch (AccessDeniedException e) {
            showError("No permission", "You don't have permission to write \"" + file + "\".");
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Could not save " + file, e);
            showError("Save failed", "Could not save \"" + file.getFileName() + "\":\n" + e.getMessage());
        }
        return false;
    }

    private boolean blockedBySearch() {
        if (simulation.isRunning()) {
            statusBar.showError("Stop the running search first");
            return true;
        }
        return false;
    }

    /** Adds ".maze" if the user typed a name without it. */
    private static Path withExtension(File file) {
        String name = file.getName();
        if (!name.toLowerCase().endsWith("." + MazeFileManager.EXTENSION)) {
            return file.toPath().resolveSibling(name + "." + MazeFileManager.EXTENSION);
        }
        return file.toPath();
    }

    /** The folder the file chooser opens in: last used folder, else data/mazes. */
    private File startDirectory() {
        String last = settings.getString(SettingsManager.KEY_LAST_DIRECTORY, null);
        if (last != null && Files.isDirectory(Path.of(last))) {
            return new File(last);
        }
        return AppPaths.MAZES_DIR.toAbsolutePath().toFile();
    }

    private void rememberDirectory(Path file) {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            settings.setString(SettingsManager.KEY_LAST_DIRECTORY, parent.toString());
        }
    }

    private void updateTitle() {
        String name = currentFile == null ? "untitled" : currentFile.getFileName().toString();
        frame.setTitle(APP_TITLE + " - " + name);
    }

    private void showError(String title, String message) {
        statusBar.showError(title);
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showWarning(String title, String message) {
        statusBar.showError(title);
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.WARNING_MESSAGE);
    }
}
