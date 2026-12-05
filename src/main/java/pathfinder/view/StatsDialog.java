package pathfinder.view;

import pathfinder.io.HistoryManager;
import pathfinder.model.RunRecord;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Shows the run history in a sortable, filterable table, plus a per-algorithm summary.
 * Click a column header to sort. The summary is computed with Streams.
 */
public class StatsDialog extends JDialog {

    private static final String ALL = "All algorithms";
    private static final String[] COLUMNS =
            {"Algorithm", "Grid", "Visited", "Path length", "Cost", "Time (µs)", "When"};

    private final HistoryManager history;
    private final DefaultTableModel model;
    private final TableRowSorter<DefaultTableModel> sorter;
    private final JComboBox<String> filter = new JComboBox<>();
    private final JLabel summary = new JLabel();
    private List<RunRecord> records = new ArrayList<>();

    public StatsDialog(JFrame owner, HistoryManager history) {
        super(owner, "Run statistics", true);
        this.history = history;

        model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {   // numbers sort as numbers, not as text
                return switch (column) {
                    case 2, 3, 4 -> Integer.class;
                    case 5 -> Long.class;
                    default -> String.class;
                };
            }
        };
        JTable table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        filter.addActionListener(e -> applyFilter());
        JButton clear = new JButton("Clear history");
        clear.addActionListener(e -> clearHistory());
        JButton close = new JButton("Close");
        close.addActionListener(e -> dispose());

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Show:"));
        top.add(filter);
        JPanel bottom = new JPanel(new BorderLayout());
        summary.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(clear);
        buttons.add(close);
        bottom.add(summary, BorderLayout.CENTER);
        bottom.add(buttons, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        reload();
        setSize(760, 480);
        setLocationRelativeTo(owner);
    }

    private void reload() {
        try {
            records = history.load();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not read the history file:\n" + e.getMessage(),
                    "History error", JOptionPane.ERROR_MESSAGE);
            records = new ArrayList<>();
        }
        model.setRowCount(0);
        for (RunRecord r : records) {
            model.addRow(new Object[]{r.algorithm(), r.rows() + "x" + r.cols(), r.visited(),
                    r.pathLength(), r.cost(), r.timeMicros(), r.timestamp().toString().replace('T', ' ')});
        }
        filter.removeAllItems();
        filter.addItem(ALL);
        records.stream().map(RunRecord::algorithm).distinct().sorted().forEach(filter::addItem);
        updateSummary();
    }

    private void applyFilter() {
        Object chosen = filter.getSelectedItem();
        sorter.setRowFilter(chosen == null || ALL.equals(chosen)
                ? null : RowFilter.regexFilter("^" + java.util.regex.Pattern.quote((String) chosen) + "$", 0));
    }

    /** Average visited cells / cost per algorithm: groupingBy + averagingInt, best (fewest visited) first. */
    private void updateSummary() {
        if (records.isEmpty()) {
            summary.setText("No runs yet. Run an algorithm and it will appear here.");
            return;
        }
        Map<String, Double> avgVisited = records.stream().collect(
                Collectors.groupingBy(RunRecord::algorithm, TreeMap::new, Collectors.averagingInt(RunRecord::visited)));
        Map<String, Double> avgCost = records.stream().collect(
                Collectors.groupingBy(RunRecord::algorithm, Collectors.averagingInt(RunRecord::cost)));
        String text = avgVisited.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.naturalOrder()))
                .map(e -> String.format("%s: avg visited %.1f, avg cost %.1f",
                        e.getKey(), e.getValue(), avgCost.get(e.getKey())))
                .collect(Collectors.joining("<br>", "<html>" + records.size() + " runs. Fewest explored cells first:<br>", "</html>"));
        summary.setText(text);
    }

    private void clearHistory() {
        int answer = JOptionPane.showConfirmDialog(this, "Delete all recorded runs?", "Clear history",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            history.clear();
            reload();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not delete the history:\n" + e.getMessage(),
                    "History error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
