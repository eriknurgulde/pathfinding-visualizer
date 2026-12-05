package pathfinder.exceptions;

/**
 * Thrown when someone tries to create a grid that is too small or too big.
 * <p>
 * It extends {@link IllegalArgumentException} (unchecked) because inside the
 * program a wrong size is a bug in the caller. Code that passes sizes typed by
 * the user ({@code NewGridDialog}) or read from a file ({@code MazeFileManager})
 * catches it specifically and turns it into a friendly message.
 */
public class InvalidGridSizeException extends IllegalArgumentException {

    public InvalidGridSizeException(int rows, int cols, int min, int max) {
        super("Grid size must be between " + min + " and " + max + " (got " + rows + " x " + cols + ")");
    }
}
