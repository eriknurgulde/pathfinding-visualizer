# Rubric to code (files under `src/main/java/pathfinder/`)

| Rubric item (points) | Where it is |
|---|---|
| **Swing GUI (20)** | `view/MainFrame` (BorderLayout, JMenuBar, key bindings), `ControlPanel` (BoxLayout), `NewGridDialog` (GridBagLayout), `StatsDialog` (JTable, TableRowSorter, JComboBox), `RaceDialog`, custom painting in `GridPanel`, mouse events in `controller/EditorController`, JFileChooser in `FileController`, SwingWorker in `SimulationController` |
| **Exceptions (20)** | Custom: `NoPathFoundException` (checked), `InvalidMazeFormatException` (checked, has line number), `InvalidGridSizeException` (unchecked). Separate catches in `FileController`, `ExecutionException` unwrapping in `SimulationController.done()`, try-with-resources in `io/`, crash guard in `main/App` |
| **File I/O (20)** | `io/MazeFileManager` (`.maze` read/write), `SettingsManager` (Properties), `AppLogger` (log file), `HistoryManager` (CSV append), autosave + `.bak` fallback in `FileController`, relative paths in `AppPaths`, sample mazes in `data/mazes/` |
| **Collections (15)** | `ArrayDeque` (BFS/DFS), `PriorityQueue` + Comparator (Dijkstra/A*/Greedy), `HashMap` parents, `HashSet` visited in `GridPanel`, `LinkedHashMap` in `AlgorithmFactory`, `List.copyOf` in `SearchResult`, undo/redo stacks in `CommandHistory`, Streams + `groupingBy` + Comparator in `StatsDialog` |
| **Design patterns (15)** | Strategy (`PathfindingAlgorithm`, `MazeGenerator`), Template Method (`AbstractSearch`, `CorridorMazeGenerator`), Factory (`AlgorithmFactory`), Observer (`GridListener`), Command (`command/`), Singleton (`SettingsManager`). Marked with `Pattern:` in the Javadoc |
| **Code quality (10)** | MVC-style packages, Javadoc comments, no hard-coded absolute paths, records and enums, no GUI code in algorithms (`SearchObserver`) |
| **Bonus (+5)** | 20 JUnit 5 tests in `src/test`, undo/redo, race mode, statistics, maze generators, autosave |
