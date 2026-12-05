package pathfinder.algorithm;

import pathfinder.model.Position;

/**
 * Receives progress events from a running search, so it can be animated.
 * <p>
 * The algorithms only know this small interface and nothing about Swing.
 * The GUI passes an implementation that publishes the events to the screen;
 * unit tests pass {@link #NONE}.
 */
public interface SearchObserver {

    /** An observer that ignores everything (used by tests and instant runs). */
    SearchObserver NONE = new SearchObserver() {
        @Override
        public void onFrontier(Position p) {
        }

        @Override
        public void onVisited(Position p) {
        }
    };

    void onFrontier(Position p) throws InterruptedException;

    /** May sleep to slow the animation down, so it can be interrupted when the user presses Stop. */
    void onVisited(Position p) throws InterruptedException;
}
