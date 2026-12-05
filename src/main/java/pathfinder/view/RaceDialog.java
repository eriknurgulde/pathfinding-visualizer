package pathfinder.view;

import pathfinder.algorithm.AlgorithmFactory;
import pathfinder.algorithm.PathfindingAlgorithm;
import pathfinder.algorithm.SearchObserver;
import pathfinder.exceptions.NoPathFoundException;
import pathfinder.model.Grid;
import pathfinder.model.Position;
import pathfinder.model.SearchResult;
import pathfinder.model.SearchStep;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/**
 * Race mode: 2 to 5 algorithms solve the SAME maze at the same time, side by side.
 * Each racer has its own copy of the grid, its own small {@link GridPanel} and its own
 * {@link SwingWorker}, so they really run in parallel. All use the same fixed delay per
 * explored cell, so an algorithm that explores fewer cells finishes first.
 */
public class RaceDialog extends JDialog {

    private static final int MIN_RACERS = 2;
    private static final int MAX_RACERS = 5;
    private static final int DELAY_MS = 15;

    private final Grid source;
    private final Map<String, JCheckBox> choices = new LinkedHashMap<>();
    private final JPanel arena = new JPanel(new GridLayout(1, 0, 6, 6));
    private final DefaultTableModel resultModel =
            new DefaultTableModel(new String[]{"Place", "Algorithm", "Visited", "Path length", "Cost"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
    private final JButton startButton = new JButton("Start race");
    private final List<Racer> racers = new ArrayList<>();
    private final List<SearchResult> finished = new ArrayList<>();
    private int pending;

    public RaceDialog(JFrame owner, Grid grid) {
        super(owner, "Algorithm race", false);   // false = not modal: you can keep the main window visible
        this.source = grid;

        JPanel picker = new JPanel(new FlowLayout(FlowLayout.LEFT));
        picker.add(new JLabel("Pick 2-5 algorithms:"));
        for (String name : AlgorithmFactory.getNames()) {
            JCheckBox box = new JCheckBox(name, choices.size() < 3);   // first three preselected
            choices.put(name, box);
            picker.add(box);
        }
        startButton.addActionListener(e -> startRace());
        picker.add(startButton);

        JTable results = new JTable(resultModel);
        JScrollPane resultScroll = new JScrollPane(results);
        resultScroll.setPreferredSize(new Dimension(600, 120));
        resultScroll.setBorder(BorderFactory.createTitledBorder("Results"));

        add(picker, BorderLayout.NORTH);
        add(arena, BorderLayout.CENTER);
        add(resultScroll, BorderLayout.SOUTH);
        setSize(1100, 620);
        setLocationRelativeTo(owner);
    }

    @Override
    public void dispose() {
        cancelAll();   // never leave background threads running after the window is closed
        super.dispose();
    }

    private void cancelAll() {
        racers.forEach(r -> r.worker.cancel(true));
    }

    private List<String> selectedNames() {
        List<String> names = new ArrayList<>();
        choices.forEach((name, box) -> {
            if (box.isSelected()) {
                names.add(name);
            }
        });
        return names;
    }

    private void startRace() {
        List<String> names = selectedNames();
        if (names.size() < MIN_RACERS || names.size() > MAX_RACERS) {
            JOptionPane.showMessageDialog(this, "Pick between " + MIN_RACERS + " and " + MAX_RACERS + " algorithms.",
                    "Race", JOptionPane.WARNING_MESSAGE);
            return;
        }
        cancelAll();
        racers.clear();
        finished.clear();
        arena.removeAll();
        resultModel.setRowCount(0);
        pending = names.size();
        startButton.setEnabled(false);

        for (String name : names) {
            Racer racer = new Racer(name, source.copy());
            racers.add(racer);
            arena.add(racer.panel);
        }
        arena.revalidate();
        arena.repaint();
        racers.forEach(r -> r.worker.execute());   // start them all together
    }

    private void racerDone() {
        pending--;
        if (pending > 0) {
            return;
        }
        startButton.setEnabled(true);
        // Best first: lowest cost, then fewest explored cells.
        finished.sort(Comparator.comparingInt(SearchResult::pathCost).thenComparingInt(SearchResult::visitedCount));
        int place = 1;
        for (SearchResult r : finished) {
            resultModel.addRow(new Object[]{place++, r.algorithmName(), r.visitedCount(), r.pathLength(), r.pathCost()});
        }
    }

    /** One lane of the race: a small view, a status label and the worker that searches. */
    private class Racer {
        final GridPanel view;
        final JPanel panel = new JPanel(new BorderLayout());
        final JLabel status = new JLabel("Running...");
        final RaceWorker worker;

        Racer(String algorithmName, Grid gridCopy) {
            view = new GridPanel(gridCopy);
            view.setPreferredSize(new Dimension(200, 200));
            panel.setBorder(BorderFactory.createTitledBorder(algorithmName));
            panel.add(view, BorderLayout.CENTER);
            panel.add(status, BorderLayout.SOUTH);
            worker = new RaceWorker(this, AlgorithmFactory.create(algorithmName), gridCopy);
        }
    }

    /** Same idea as the SwingWorker in SimulationController, but one per racer. */
    private class RaceWorker extends SwingWorker<SearchResult, SearchStep> implements SearchObserver {
        private final Racer racer;
        private final PathfindingAlgorithm algorithm;
        private final Grid grid;

        RaceWorker(Racer racer, PathfindingAlgorithm algorithm, Grid grid) {
            this.racer = racer;
            this.algorithm = algorithm;
            this.grid = grid;
        }

        @Override
        protected SearchResult doInBackground() throws Exception {
            return algorithm.search(grid, this);
        }

        @Override
        public void onFrontier(Position p) {
            publish(new SearchStep(SearchStep.Type.FRONTIER, p));
        }

        @Override
        public void onVisited(Position p) throws InterruptedException {
            publish(new SearchStep(SearchStep.Type.VISITED, p));
            Thread.sleep(DELAY_MS);
        }

        @Override
        protected void process(List<SearchStep> steps) {
            if (!isCancelled()) {
                steps.forEach(racer.view::applyStep);
            }
        }

        @Override
        protected void done() {
            try {
                SearchResult result = get();
                racer.view.showPath(result.path());
                racer.status.setText("Done: " + result.visitedCount() + " visited, cost " + result.pathCost());
                finished.add(result);
            } catch (CancellationException e) {
                return;   // window closed or a new race started: do not touch the results
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException e) {
                racer.status.setText(e.getCause() instanceof NoPathFoundException
                        ? "No path" : "Error: " + e.getCause().getMessage());
            }
            racerDone();
        }
    }
}
