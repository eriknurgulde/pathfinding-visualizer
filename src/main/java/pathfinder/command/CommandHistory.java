package pathfinder.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Undo/redo history made of two stacks.
 * <ul>
 *   <li>Doing a new command pushes it on the undo stack and empties the redo stack.</li>
 *   <li>Undo pops from the undo stack, reverts it, and pushes it on the redo stack.</li>
 *   <li>Redo does the opposite.</li>
 * </ul>
 */
public class CommandHistory {

    private static final int MAX_SIZE = 100;

    // Deque used as stacks (push/pop on the front). A Deque, and not java.util.Stack,
    // because we also need removeLast() to drop the OLDEST command when the history is full.
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final List<Runnable> listeners = new ArrayList<>();

    /** Runs the command and records it. */
    public void execute(Command command) {
        command.execute();
        record(command);
    }

    /** Records a command whose effect has already been applied (a finished mouse stroke). */
    public void record(Command command) {
        undoStack.push(command);
        if (undoStack.size() > MAX_SIZE) {
            undoStack.removeLast();
        }
        redoStack.clear();   // a new action makes the old "future" invalid
        fireChanged();
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /** @return the undone command's name, or null if there was nothing to undo */
    public String undo() {
        if (undoStack.isEmpty()) {
            return null;
        }
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        fireChanged();
        return command.getName();
    }

    /** @return the redone command's name, or null if there was nothing to redo */
    public String redo() {
        if (redoStack.isEmpty()) {
            return null;
        }
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        fireChanged();
        return command.getName();
    }

    /** Called whenever the stacks change, so buttons can be enabled/disabled. */
    public void addListener(Runnable listener) {
        listeners.add(listener);
    }

    private void fireChanged() {
        listeners.forEach(Runnable::run);
    }
}
