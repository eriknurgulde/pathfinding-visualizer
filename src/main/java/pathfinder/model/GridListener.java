package pathfinder.model;

/**
 * Pattern: Observer.
 * <p>
 * {@link Grid} is the subject; anything that must react when the grid changes
 * (for example {@code GridPanel}, which repaints) implements this interface and
 * registers itself with {@link Grid#addListener(GridListener)}.
 * The model never needs to know which views exist.
 */
@FunctionalInterface
public interface GridListener {
    void gridChanged(Grid grid);
}
