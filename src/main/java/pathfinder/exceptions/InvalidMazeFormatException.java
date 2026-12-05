package pathfinder.exceptions;

/**
 * Thrown when a {@code .maze} file can't be understood: empty file, missing
 * header, a number that isn't a number, an unknown cell symbol, wrong row length...
 * <p>
 * It remembers the line number so the user is told exactly where the file is broken.
 * Checked, because a damaged file is an expected situation the caller must handle.
 */
public class InvalidMazeFormatException extends Exception {

    private final int lineNumber;

    public InvalidMazeFormatException(String message, int lineNumber) {
        this(message, lineNumber, null);
    }

    /**
     * @param lineNumber 1-based line in the file, or 0 if the problem isn't on one line
     * @param cause      the low-level exception (e.g. NumberFormatException), kept for the log
     */
    public InvalidMazeFormatException(String message, int lineNumber, Throwable cause) {
        super(lineNumber > 0 ? "Line " + lineNumber + ": " + message : message, cause);
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }
}
