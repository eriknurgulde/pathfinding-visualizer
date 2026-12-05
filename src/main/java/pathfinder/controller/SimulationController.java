package pathfinder.controller;

import pathfinder.algorithm.AlgorithmFactory;
import pathfinder.algorithm.PathfindingAlgorithm;
import pathfinder.algorithm.SearchObserver;
import pathfinder.exceptions.NoPathFoundException;
import pathfinder.io.HistoryManager;
import pathfinder.model.RunRecord;
import pathfinder.model.Grid;
import pathfinder.model.Position;
import pathfinder.model.SearchResult;
import pathfinder.model.SearchStep;
import pathfinder.view.GridPanel;
import pathfinder.view.StatusBar;

import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Runs the selected algorithm and animates it.
 * <p>
 * The search runs in a {@link SwingWorker} (a background thread), so the window
 * stays responsive while it sleeps between steps. The worker never touches Swing
 * components directly: it calls {@code publish()}, and Swing delivers those steps
 * to {@code process()} on the Event Dispatch Thread, where it is safe to update the view.
 */
public class SimulationController {

    private static final Logger LOGGER = Logger.getLogger(SimulationController.class.getName());

    public static final int MIN_SPEED = 1;
    public static final int MAX_SPEED = 10;
    public static final int DEFAULT_SPEED = 6;

    private final Grid grid;
    private final GridPanel view;
    private final StatusBar statusBar;
    private final EditorController editor;

    // volatile: written by the GUI thread (slider), read by the worker thread.
    private volatile int delayMillis;
    private SearchWorker worker;
    private final HistoryManager history = new HistoryManager();
    private Consumer<Boolean> runningListener = running -> { };

    public SimulationController(Grid grid, GridPanel view, StatusBar statusBar, EditorController editor) {
        this.grid = grid;
        this.view = view;
        this.statusBar = statusBar;
        this.editor = editor;
        setSpeed(DEFAULT_SPEED);
    }

    /** The control panel uses this to enable/disable its buttons. */
    public void setRunningListener(Consumer<Boolean> listener) {
        this.runningListener = listener;
    }

    /** Speed 1..10 becomes a delay per explored cell: 200, 100, 50, ... ms; speed 10 = no delay. */
    public void setSpeed(int speed) {
        delayMillis = speed >= MAX_SPEED ? 0 : 200 >> (speed - 1);
    }

    public boolean isRunning() {
        return worker != null && !worker.isDone();
    }

    public void start(String algorithmName) {
        if (isRunning()) {
            return;
        }
        PathfindingAlgorithm algorithm;
        try {
            algorithm = AlgorithmFactory.create(algorithmName);
        } catch (IllegalArgumentException e) {
            statusBar.showError(e.getMessage());
            return;
        }
        view.clearSearch();
        editor.setEnabled(false);
        statusBar.showMessage("Running " + algorithm.getName() + "...");
        // The worker gets a COPY of the grid, so the background thread never reads
        // an object that the GUI thread might change at the same time.
        worker = new SearchWorker(algorithm, grid.copy());
        runningListener.accept(true);
        worker.execute();
    }

    /** cancel(true) interrupts the worker thread; its Thread.sleep() then throws InterruptedException. */
    public void stop() {
        if (isRunning()) {
            worker.cancel(true);
        }
    }

    public void clearPath() {
        if (!isRunning()) {
            view.clearSearch();
            statusBar.showMessage("Path cleared");
        }
    }

    // ---------------------------------------------------------------- background worker

    /**
     * SwingWorker&lt;result type, type of intermediate values&gt;. It is also the
     * SearchObserver of the algorithm, so every step goes through publish().
     */
    private class SearchWorker extends SwingWorker<SearchResult, SearchStep> implements SearchObserver {

        private final PathfindingAlgorithm algorithm;
        private final Grid snapshot;
        private volatile long computeMicros;
        private volatile long sleptNanos;   // time spent in animation delays, subtracted from the run time

        SearchWorker(PathfindingAlgorithm algorithm, Grid snapshot) {
            this.algorithm = algorithm;
            this.snapshot = snapshot;
        }

        /** Runs on the background thread. */
        @Override
        protected SearchResult doInBackground() throws Exception {
            long begin = System.nanoTime();
            SearchResult result = algorithm.search(snapshot, this);
            computeMicros = Math.max(0, (System.nanoTime() - begin - sleptNanos) / 1000);
            return result;
        }

        @Override
        public void onFrontier(Position p) {
            publish(new SearchStep(SearchStep.Type.FRONTIER, p));
        }

        @Override
        public void onVisited(Position p) throws InterruptedException {
            publish(new SearchStep(SearchStep.Type.VISITED, p));
            int delay = delayMillis;
            if (delay > 0) {
                long t = System.nanoTime();
                Thread.sleep(delay);
                sleptNanos += System.nanoTime() - t;
            }
        }

        /** Runs on the EDT; receives the published steps, possibly several at once. */
        @Override
        protected void process(List<SearchStep> steps) {
            if (isCancelled()) {
                return;
            }
            for (SearchStep step : steps) {
                view.applyStep(step);
            }
        }

        /** A history failure must never break a successful search, so it is only logged. */
        private void saveRecord(SearchResult result) {
            RunRecord record = new RunRecord(result.algorithmName(), snapshot.getRows(), snapshot.getCols(),
                    result.visitedCount(), result.pathLength(), result.pathCost(), computeMicros,
                    LocalDateTime.now().withNano(0));
            try {
                history.append(record);
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Could not save run history", e);
            }
        }

        /** Runs on the EDT when the search finished, failed or was cancelled. */
        @Override
        protected void done() {
            if (worker != this) {
                return;   // an older, cancelled run finishing late: a newer run owns the GUI now
            }
            try {
                SearchResult result = get();
                view.showPath(result.path());
                statusBar.showMessage(String.format("%s: path length %d, cost %d, explored %d cells",
                        result.algorithmName(), result.pathLength(), result.pathCost(), result.visitedCount()));
                saveRecord(result);
            } catch (CancellationException e) {
                statusBar.showMessage("Search stopped");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                // get() wraps whatever doInBackground() threw; the real exception is the cause.
                Throwable cause = e.getCause();
                if (cause instanceof NoPathFoundException noPath) {
                    statusBar.showError(noPath.getMessage());
                    JOptionPane.showMessageDialog(view,
                            noPath.getMessage() + ".\nThe end is walled off. Remove some walls and try again.",
                            "No path", JOptionPane.WARNING_MESSAGE);
                } else {
                    LOGGER.log(Level.SEVERE, "Search failed", cause);
                    statusBar.showError("Search failed: " + cause);
                    JOptionPane.showMessageDialog(view, "Unexpected error during search:\n" + cause,
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } finally {
                editor.setEnabled(true);
                runningListener.accept(false);
            }
        }
    }
}
