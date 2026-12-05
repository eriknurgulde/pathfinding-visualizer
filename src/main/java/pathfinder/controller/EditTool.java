package pathfinder.controller;

/** The drawing tools the user can pick in the side panel. */
public enum EditTool {
    WALL("Wall", "Draw walls (1)"),
    MUD("Mud", "Draw mud: walkable, but costs 5 (2)"),
    ERASE("Erase", "Erase walls and mud (3), or right-drag with any tool"),
    START("Start", "Move the start cell (4)"),
    END("End", "Move the end cell (5)");

    private final String label;
    private final String tooltip;

    EditTool(String label, String tooltip) {
        this.label = label;
        this.tooltip = tooltip;
    }

    public String getLabel() {
        return label;
    }

    public String getTooltip() {
        return tooltip;
    }
}
