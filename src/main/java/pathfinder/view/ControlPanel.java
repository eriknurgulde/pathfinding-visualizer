package pathfinder.view;

import pathfinder.algorithm.AlgorithmFactory;
import pathfinder.controller.EditTool;
import pathfinder.controller.EditorController;
import pathfinder.controller.SimulationController;
import pathfinder.generator.MazeGenerator;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.EnumMap;
import java.util.Map;

/**
 * The side panel: algorithm choice, speed, run/stop buttons and the drawing tools.
 * It only forwards user actions to the controllers; it contains no logic itself.
 */
public class ControlPanel extends JPanel {

    private final EditorController editor;
    private final SimulationController simulation;

    // EnumMap: one button per tool, looked up by tool (e.g. when a keyboard shortcut selects it).
    private final Map<EditTool, JToggleButton> toolButtons = new EnumMap<>(EditTool.class);
    private final JComboBox<String> algorithmBox = new JComboBox<>(AlgorithmFactory.getNames().toArray(new String[0]));
    private final JTextArea descriptionArea = new JTextArea(5, 18);
    private final JSlider speedSlider = new JSlider(SimulationController.MIN_SPEED,
            SimulationController.MAX_SPEED, SimulationController.DEFAULT_SPEED);
    private final JButton runButton = new JButton("Run");
    private final JButton stopButton = new JButton("Stop");
    private final JButton clearPathButton = new JButton("Clear path");
    private final JButton clearGridButton = new JButton("Clear grid");
    private final JButton undoButton = new JButton("Undo");
    private final JButton redoButton = new JButton("Redo");
    private final JComboBox<MazeGenerator> generatorBox =
            new JComboBox<>(MazeGenerator.all().toArray(new MazeGenerator[0]));
    private final JButton generateButton = new JButton("Generate maze");
    private boolean running;

    public ControlPanel(EditorController editor, SimulationController simulation) {
        this.editor = editor;
        this.simulation = simulation;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(createAlgorithmSection());
        add(createMazeSection());
        add(createToolSection());
        add(createEditSection());
        simulation.setRunningListener(this::setRunning);
        editor.getHistory().addListener(this::updateUndoButtons);
        setRunning(false);
    }

    public String getSelectedAlgorithm() {
        return (String) algorithmBox.getSelectedItem();
    }

    /** Selects an algorithm by name; unknown names (e.g. from an edited settings file) are ignored. */
    public void setSelectedAlgorithm(String name) {
        if (AlgorithmFactory.getNames().contains(name)) {
            algorithmBox.setSelectedItem(name);
        }
    }

    public int getSpeed() {
        return speedSlider.getValue();
    }

    /** Moving the slider also fires its ChangeListener, which updates the simulation speed. */
    public void setSpeed(int speed) {
        speedSlider.setValue(speed);
    }

    /** Selects a tool button from code (keyboard shortcuts). */
    public void selectTool(EditTool tool) {
        if (toolButtons.get(tool).isEnabled()) {
            toolButtons.get(tool).doClick();
        }
    }

    // ---------------------------------------------------------------- sections

    private JPanel createAlgorithmSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Algorithm"));

        algorithmBox.addActionListener(e -> updateDescription());
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setOpaque(false);
        descriptionArea.setFont(new JLabel().getFont());
        updateDescription();

        JPanel speedPanel = new JPanel(new BorderLayout(4, 0));
        speedPanel.add(new JLabel("Speed"), BorderLayout.WEST);
        speedPanel.add(speedSlider, BorderLayout.CENTER);
        speedSlider.addChangeListener(e -> simulation.setSpeed(speedSlider.getValue()));

        JPanel buttons = new JPanel(new GridLayout(1, 2, 4, 0));
        runButton.addActionListener(e -> simulation.start(getSelectedAlgorithm()));
        stopButton.addActionListener(e -> simulation.stop());
        buttons.add(runButton);
        buttons.add(stopButton);

        for (JComponent c : new JComponent[]{algorithmBox, descriptionArea, speedPanel, buttons, clearPathButton}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(c);
            panel.add(Box.createVerticalStrut(4));
        }
        clearPathButton.addActionListener(e -> simulation.clearPath());
        clearPathButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, clearPathButton.getPreferredSize().height));
        return fixHeight(panel);
    }

    private JPanel createToolSection() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Draw"));
        ButtonGroup group = new ButtonGroup();   // only one tool can be selected at a time

        for (EditTool tool : EditTool.values()) {
            JToggleButton button = new JToggleButton(tool.getLabel());
            button.setToolTipText(tool.getTooltip());
            button.addActionListener(e -> editor.setCurrentTool(tool));
            group.add(button);
            panel.add(button);
            toolButtons.put(tool, button);
        }
        toolButtons.get(editor.getCurrentTool()).setSelected(true);
        return fixHeight(panel);
    }

    private JPanel createMazeSection() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Maze"));
        generateButton.addActionListener(e ->
                editor.generateMaze((MazeGenerator) generatorBox.getSelectedItem()));
        panel.add(generatorBox);
        panel.add(generateButton);
        return fixHeight(panel);
    }

    private JPanel createEditSection() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.setBorder(BorderFactory.createTitledBorder("Edit"));
        JPanel undoRedo = new JPanel(new GridLayout(1, 2, 4, 0));
        undoButton.addActionListener(e -> editor.undo());
        redoButton.addActionListener(e -> editor.redo());
        undoButton.setToolTipText("Ctrl+Z");
        redoButton.setToolTipText("Ctrl+Y");
        undoRedo.add(undoButton);
        undoRedo.add(redoButton);
        clearGridButton.addActionListener(e -> editor.clearGrid());
        panel.add(undoRedo);
        panel.add(clearGridButton);
        return fixHeight(panel);
    }

    private void updateUndoButtons() {
        undoButton.setEnabled(!running && editor.getHistory().canUndo());
        redoButton.setEnabled(!running && editor.getHistory().canRedo());
    }

    private void updateDescription() {
        descriptionArea.setText(AlgorithmFactory.create(getSelectedAlgorithm()).getDescription());
    }

    /** While a search runs, only Stop and the speed slider stay usable. */
    private void setRunning(boolean running) {
        this.running = running;
        updateUndoButtons();
        generatorBox.setEnabled(!running);
        generateButton.setEnabled(!running);
        runButton.setEnabled(!running);
        stopButton.setEnabled(running);
        algorithmBox.setEnabled(!running);
        clearPathButton.setEnabled(!running);
        clearGridButton.setEnabled(!running);
        toolButtons.values().forEach(b -> b.setEnabled(!running));
    }

    /** Stops BoxLayout from stretching a section vertically. */
    private static JPanel fixHeight(JPanel panel) {
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }
}
