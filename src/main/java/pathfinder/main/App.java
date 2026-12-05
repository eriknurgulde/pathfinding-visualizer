package pathfinder.main;

import pathfinder.io.AppLogger;
import pathfinder.view.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Entry point of the application. */
public final class App {

    private static final Logger LOGGER = Logger.getLogger(App.class.getName());

    private App() {
    }

    public static void main(String[] args) {
        AppLogger.setup();
        installCrashGuard();
        LOGGER.info("Application starting");

        // All Swing work must happen on the Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(() -> {
            useSystemLookAndFeel();
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
            frame.restoreLastSession();
        });
    }

    /**
     * Last line of defence: if any exception is not caught anywhere, log it and
     * show a message instead of letting the program die silently.
     */
    private static void installCrashGuard() {
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            LOGGER.log(Level.SEVERE, "Uncaught exception in " + thread.getName(), error);
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(null,
                    "Something unexpected went wrong:\n" + error
                            + "\n\nDetails were written to data/app.log.",
                    "Unexpected error", JOptionPane.ERROR_MESSAGE));
        });
    }

    /** Makes the window look like a native Windows app. Falls back to the default look if that fails. */
    private static void useSystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException
                 | IllegalAccessException | UnsupportedLookAndFeelException e) {
            LOGGER.log(Level.WARNING, "Could not set system look and feel, using default", e);
        }
    }
}
