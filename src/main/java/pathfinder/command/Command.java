package pathfinder.command;

/**
 * Pattern: Command.
 * <p>
 * Every change to the maze is wrapped in an object that knows how to do itself
 * ({@link #execute()}) and how to reverse itself ({@link #undo()}). Storing these
 * objects in {@link CommandHistory} is what makes undo/redo possible.
 */
public interface Command {

    /** Applies the change (also used for redo). */
    void execute();

    /** Reverts the change. */
    void undo();

    /** Short text for the menu, e.g. "Undo Paint WALL". */
    String getName();
}
