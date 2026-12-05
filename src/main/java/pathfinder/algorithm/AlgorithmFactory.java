package pathfinder.algorithm;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Pattern: Factory.
 * <p>
 * Creates algorithm objects from their display name (the value chosen in the
 * combo box). The GUI never writes {@code new AStarSearch()}, so it doesn't
 * depend on the concrete classes. A fresh object is created each time because
 * an algorithm keeps its frontier in a field during a search.
 */
public final class AlgorithmFactory {

    // LinkedHashMap: lookup by name like a HashMap, but keeps insertion order,
    // so the combo box always lists the algorithms in this order.
    private static final Map<String, Supplier<PathfindingAlgorithm>> REGISTRY = new LinkedHashMap<>();

    static {
        register(BfsSearch::new);
        register(DfsSearch::new);
        register(DijkstraSearch::new);
        register(AStarSearch::new);
        register(GreedySearch::new);
    }

    private AlgorithmFactory() {
    }

    private static void register(Supplier<PathfindingAlgorithm> supplier) {
        REGISTRY.put(supplier.get().getName(), supplier);
    }

    /** All algorithm names, in display order. */
    public static List<String> getNames() {
        return new ArrayList<>(REGISTRY.keySet());
    }

    /**
     * Creates a new algorithm instance.
     *
     * @throws IllegalArgumentException if no algorithm has that name
     */
    public static PathfindingAlgorithm create(String name) {
        Supplier<PathfindingAlgorithm> supplier = REGISTRY.get(name);
        if (supplier == null) {
            throw new IllegalArgumentException("Unknown algorithm: " + name);
        }
        return supplier.get();
    }
}
