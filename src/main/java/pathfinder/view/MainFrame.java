package pathfinder.view;

import pathfinder.controller.EditTool;
import pathfinder.controller.EditorController;
import pathfinder.controller.SimulationController;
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
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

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

    private static final int DEFAULT_ROWS = 25;
    private static final int DEFAULT_COLS = 40;

    private final Grid grid;
    private final GridPanel gridPanel;
    private final StatusBar statusBar;
    private final EditorController editor;
    private final SimulationController simulation;
    private final ControlPanel controlPanel;

    public MainFrame() {
        super("Pathfinding Visualizer");

        // Model, views and controllers
        grid = new Grid(DEFAULT_ROWS, DEFAULT_COLS);
        gridPanel = new GridPanel(grid);
        statusBar = new StatusBar();
        editor = new EditorController(grid, gridPanel, statusBar);
        simulation = new SimulationController(grid, gridPanel, statusBar, editor);
        controlPanel = new ControlPanel(editor, simulation);

        // Layout
        setLayout(new BorderLayout());
        add(controlPanel, BorderLayout.WEST);
        add(gridPanel, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);
        setJMenuBar(createMenuBar());
        installToolShortcuts();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);   // centre on screen
        statusBar.showMessage("Draw walls with the left mouse button, erase with the right");
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> dispose());
        fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("Edit");
        editMenu.setMnemonic(KeyEvent.VK_E);
        JMenuItem undoItem = new JMenuItem("Undo");
        undoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Z, InputEvent.CTRL_DOWN_MASK));
        undoItem.addActionListener(e -> editor.undo());
        JMenuItem redoItem = new JMenuItem("Redo");
        redoItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Y, InputEvent.CTRL_DOWN_MASK));
        redoItem.addActionListener(e -> editor.redo());
        editMenu.add(undoItem);
        editMenu.add(redoItem);
        editMenu.addSeparator();
        JMenuItem clearItem = new JMenuItem("Clear grid");
        clearItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0));
        clearItem.addActionListener(e -> editor.clearGrid());
        editMenu.add(clearItem);

        JMenu runMenu = new JMenu("Run");
        runMenu.setMnemonic(KeyEvent.VK_R);
        JMenuItem runItem = new JMenuItem("Run selected algorithm");
        runItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
        runItem.addActionListener(e -> simulation.start(controlPanel.getSelectedAlgorithm()));
        JMenuItem stopItem = new JMenuItem("Stop");
        stopItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0));
        stopItem.addActionListener(e -> simulation.stop());
        JMenuItem clearPathItem = new JMenuItem("Clear path");
        clearPathItem.addActionListener(e -> simulation.clearPath());
        runMenu.add(runItem);
        runMenu.add(stopItem);
        runMenu.add(clearPathItem);

        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Pathfinding Visualizer\nOOP endterm project (Java Swing)",
                "About", JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);

        bar.add(fileMenu);
        bar.add(editMenu);
        bar.add(runMenu);
        bar.add(helpMenu);
        return bar;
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
