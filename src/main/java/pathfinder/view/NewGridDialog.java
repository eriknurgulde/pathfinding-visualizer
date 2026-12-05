package pathfinder.view;

import pathfinder.exceptions.InvalidGridSizeException;
import pathfinder.model.Grid;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.util.Optional;

/**
 * Modal dialog that asks for the size of a new, empty grid.
 * <p>
 * Shows input validation in two layers: first obvious problems are checked
 * (empty field), then parsing and grid creation are wrapped in try/catch for
 * {@link NumberFormatException} and {@link InvalidGridSizeException}. Errors are
 * shown inside the dialog, so the user can fix the value without starting over.
 */
public class NewGridDialog extends JDialog {

    private final JTextField rowsField = new JTextField(6);
    private final JTextField colsField = new JTextField(6);
    private final JLabel errorLabel = new JLabel(" ");
    private Grid result;

    public NewGridDialog(Frame owner, int defaultRows, int defaultCols) {
        super(owner, "New grid", true);   // true = modal: blocks the main window until closed
        rowsField.setText(Integer.toString(defaultRows));
        colsField.setText(Integer.toString(defaultCols));
        errorLabel.setForeground(new Color(0xC1121F));

        // GridBagLayout: a small form with labels in one column and fields in the other.
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0;
        gc.gridy = 0;
        form.add(new JLabel("Rows:"), gc);
        gc.gridx = 1;
        form.add(rowsField, gc);
        gc.gridx = 0;
        gc.gridy = 1;
        form.add(new JLabel("Columns:"), gc);
        gc.gridx = 1;
        form.add(colsField, gc);
        gc.gridx = 0;
        gc.gridy = 2;
        gc.gridwidth = 2;
        form.add(new JLabel("Each between " + Grid.MIN_SIZE + " and " + Grid.MAX_SIZE + "."), gc);
        gc.gridy = 3;
        form.add(errorLabel, gc);

        JButton okButton = new JButton("Create");
        JButton cancelButton = new JButton("Cancel");
        okButton.addActionListener(e -> onCreate());
        cancelButton.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(okButton);
        buttons.add(cancelButton);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(okButton);   // Enter = Create
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Shows the dialog and waits; returns the new grid, or empty if the user cancelled. */
    public Optional<Grid> showDialog() {
        setVisible(true);   // modal: this line blocks until dispose() is called
        return Optional.ofNullable(result);
    }

    private void onCreate() {
        String rowsText = rowsField.getText().trim();
        String colsText = colsField.getText().trim();
        if (rowsText.isEmpty() || colsText.isEmpty()) {
            showError("Please fill in both fields.");
            return;
        }
        try {
            int rows = Integer.parseInt(rowsText);
            int cols = Integer.parseInt(colsText);
            result = new Grid(rows, cols);
            dispose();
        } catch (NumberFormatException e) {
            showError("Please enter whole numbers only.");
        } catch (InvalidGridSizeException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        pack();
    }
}
