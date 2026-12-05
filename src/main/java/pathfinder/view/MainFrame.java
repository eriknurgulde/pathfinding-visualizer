package pathfinder.view;

import pathfinder.controller.EditTool;
import pathfinder.controller.EditorController;
import pathfinder.controller.FileController;
import pathfinder.controller.SimulationController;
import pathfinder.io.HistoryManager;
import pathfinder.io.SettingsManager;
import pathfinder.model.Grid;

import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The main window. It creates the model, views and controllers and connects them
 * ("wiring"), then lays them out with a BorderLayout:
 * <pre>
 *  +-----------------------------+
 *  | menu bar                    |
 *  +---------+-------------------+
 *  | control |                   |
 *  | panel   |    grid panel     |
 *  | (WEST)  |    (CENTER)       |
 *  +---------+-------------------+
 *  | status bar (SOUTH)          |
 *  +-----------------------------+
 * </pre>
 */
public class MainFrame extends JFrame {

    private static final Logger LOGGER = Logger.getLogger(MainFrame.class.getName());
    private static final int DEFAULT_ROWS = 25;
    private static final int DEFAULT_COLS = 40;

    private final SettingsManager settings = SettingsManager.getInstance();
    private final Grid grid;
    private final GridPanel gridPanel;
    private final StatusBar statusBar;
    private final EditorController editor;
    private final SimulationController simulation;
    private final FileController files;
    private final ControlPanel controlPanel;

    public MainFrame() {
        super("Pathfinding Visualizer");

        // Model, views and controllers
        grid = new Grid(
                settings.getInt(SettingsManager.KEY_ROWS, DEFAULT_ROWS, Grid.MIN_SIZE, Grid.MAX_SIZE),
                settings.getInt(SettingsManager.KEY_COLS, DEFAULT_COLS, Grid.MIN_SIZE, Grid.MAX_SIZE));
        gridPanel = new GridPanel(grid);
        statusBar = new StatusBar();
        editor = new EditorController(grid, gridPanel, statusBar);
        simulation = new SimulationController(grid, gridPanel, statusBar, editor);
        files = new FileController(this, grid, editor, simulation, statusBar);
        controlPanel = new ControlPanel(editor, simulation);
        applySettings();

        // Layout
        setLayout(new BorderLayout());
        add(controlPanel, BorderLayout.WEST);
        add(gridPanel, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
        setJMenuBar(createMenuBar());
        installToolShortcuts();

        // Closing the window goes through exitApplication(), which autosaves first.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        pack();
        setLocationRelativeTo(null);   // centre on screen
        statusBar.showMessage("Draw walls with the left mouse button, erase with the right");
    }

    /** Called once the window is visible, so any warning dialog appears on top of it. */
    public void restoreLastSession() {
        files.restoreLastSession();
    }

    // ---------------------------------------------------------------- settings and exit

    private void applySettings() {
        controlPanel.setSelectedAlgorithm(settings.getString(SettingsManager.KEY_ALGORITHM, ""));
        controlPanel.setSpeed(settings.getInt(SettingsManager.KEY_SPEED, SimulationController.DEFAULT_SPEED,
                SimulationController.MIN_SPEED, SimulationController.MAX_SPEED));
    }

    private void exitApplication() {
        simulation.stop();
        settings.setString(SettingsManager.KEY_ALGORITHM, controlPanel.getSelectedAlgorithm());
        settings.setInt(SettingsManager.KEY_SPEED, controlPanel.getSpeed());
        try {
            settings.save();
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Could not save settings", e);   // not worth stopping the exit for
        }
        if (!files.autosave()) {
            int answer = JOptionPane.showConfirmDialog(this,
                    "Your maze could not be autosaved (see data/app.log).\nExit anyway?",
                    "Autosave failed", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
        System.exit(0);
    }

    // ---------------------------------------------------------------- menus

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        fileMenu.add(item("New grid...", KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK, e -> files.newGrid()));
        fileMenu.add(item("Open...", KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK, e -> files.open()));
        fileMenu.add(item("Save", KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK, e -> files.save()));
        fileMenu.add(item("Save as...", KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK,
                e -> files.saveAs()));
        fileMenu.addSeparator();
        fileMenu.add(item("Exit", 0, 0, e -> exitApplication()));

        JMenu editMenu = new JMenu("Edit");
        editMenu.setMnemonic(KeyEvent.VK_E);
        editMenu.add(item("Undo", KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK, e -> editor.undo()));
        editMenu.add(item("Redo", KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK, e -> editor.redo()));
        editMenu.addSeparator();
        editMenu.add(item("Clear grid", KeyEvent.VK_DELETE, 0, e -> editor.clearGrid()));

        JMenu runMenu = new JMenu("Run");
        runMenu.setMnemonic(KeyEvent.VK_R);
        runMenu.add(item("Run selected algorithm", KeyEvent.VK_F5, 0,
                e -> simulation.start(controlPanel.getSelectedAlgorithm())));
        runMenu.add(item("Stop", KeyEvent.VK_ESCAPE, 0, e -> simulation.stop()));
        runMenu.add(item("Clear path", 0, 0, e -> simulation.clearPath()));
        runMenu.addSeparator();
        runMenu.add(item("Race algorithms...", KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK,
                e -> new RaceDialog(this, grid).setVisible(true)));
        runMenu.add(item("Statistics...", KeyEvent.VK_T, InputEvent.CTRL_DOWN_MASK,
                e -> new StatsDialog(this, new HistoryManager()).setVisible(true)));

        JMenu helpMenu = new JMenu("Help");
        helpMenu.add(item("About", 0, 0, e -> JOptionPane.showMessageDialog(this,
                "Pathfinding Visualizer\nOOP endterm project (Java Swing)",
                "About", JOptionPane.INFORMATION_MESSAGE)));

        bar.add(fileMenu);
        bar.add(editMenu);
        bar.add(runMenu);
        bar.add(helpMenu);
        return bar;
    }

    /** Creates a menu item; keyCode 0 means "no keyboard shortcut". */
    private static JMenuItem item(String text, int keyCode, int modifiers, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        if (keyCode != 0) {
            item.setAccelerator(KeyStroke.getKeyStroke(keyCode, modifiers));
        }
        item.addActionListener(action);
        return item;
    }

    /**
     * Keys 1-5 select the drawing tools. Key bindings (InputMap + ActionMap) work
     * no matter which component has focus, unlike a plain KeyListener.
     */
    private void installToolShortcuts() {
        JComponent root = getRootPane();
        EditTool[] tools = EditTool.values();
        for (int i = 0; i < tools.length; i++) {
            EditTool tool = tools[i];
            String actionName = "tool-" + tool.name();
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                    .put(KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), actionName);
            root.getActionMap().put(actionName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    controlPanel.selectTool(tool);
                }
            });
        }
    }
}
