package pathfinder.main;

import pathfinder.view.MainFrame;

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
        // All Swing work must happen on the Event Dispatch Thread (EDT).
        SwingUtilities.invokeLater(() -> {
            useSystemLookAndFeel();
            new MainFrame().setVisible(true);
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
