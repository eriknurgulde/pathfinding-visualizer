package pathfinder.model;

/**
 * One animation event sent from the background search thread to the GUI:
 * "this cell was added to the frontier" or "this cell was visited".
 */
public record SearchStep(Type type, Position position) {

    public enum Type {
        FRONTIER,   // discovered, waiting to be explored
        VISITED     // taken out of the frontier and explored
    }
}
