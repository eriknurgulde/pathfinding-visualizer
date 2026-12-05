package pathfinder.view;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;

/**
 * The strip at the bottom of the window: a message on the left
 * (normal or error) and information about the hovered cell on the right.
 */
public class StatusBar extends JPanel {

    private static final Color NORMAL_COLOR = new Color(0x333333);
    private static final Color ERROR_COLOR = new Color(0xC1121F);

    private final JLabel messageLabel = new JLabel("Ready");
    private final JLabel cellLabel = new JLabel(" ");

    public StatusBar() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(messageLabel, BorderLayout.WEST);
        add(cellLabel, BorderLayout.EAST);
    }

    public void showMessage(String text) {
        messageLabel.setForeground(NORMAL_COLOR);
        messageLabel.setText(text);
    }

    public void showError(String text) {
        messageLabel.setForeground(ERROR_COLOR);
        messageLabel.setText(text);
    }

    public void showCellInfo(String text) {
        cellLabel.setText(text.isEmpty() ? " " : text);
    }
}
