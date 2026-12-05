# Demo cheat-sheet (about 8 minutes)

**Before:** build once (`mvn -q package`), start `App` from IntelliJ, delete `data/history.csv` for a clean stats table.

1. **Draw** (GUI, collections): paint walls and a mud band, move start/end, undo/redo (Command).
2. **Run** BFS then A*: point out the fewer visited cells; speed slider; Stop. (Strategy, SwingWorker: the window stays responsive.)
3. **Mud**: open `data/mazes/mud-detour.maze`, run Dijkstra vs BFS: the cost differs (weighted vs unweighted).
4. **No path** (exceptions): open `no-path.maze`, run: friendly dialog from `NoPathFoundException`.
5. **Broken file** (exceptions, file I/O): open `broken-on-purpose.maze`: error message with the line number.
6. **Generate** a maze (Backtracker/Prim), then **Save as** and **Open** it again.
7. **Race** (`Ctrl+R`): 3 algorithms side by side, show the results table.
8. **Statistics** (`Ctrl+T`): sort a column, filter by algorithm, read the Streams summary.
9. **Autosave**: close the app, reopen: the maze comes back. (Optional: corrupt `data/autosave.maze` to show the `.bak` fallback.)

## Questions you will probably get
- *Why does the search run on `grid.copy()`?* So the background thread never reads a grid the GUI thread is editing.
- *Why SwingWorker?* `Thread.sleep` for the animation would freeze the EDT; `publish`/`process` update the view safely on the EDT.
- *Template Method here?* `AbstractSearch.search` is the fixed loop; subclasses only choose the frontier (queue, stack, priority queue).
- *Why is `InvalidGridSizeException` unchecked?* It is a programmer/input-validation error caught by the dialog; the file ones are expected failures the caller must handle.
- *Singleton?* `SettingsManager`: one shared settings file, one instance.
- *A* vs Dijkstra?* A* adds a heuristic (Manhattan distance) to the cost, so it explores fewer cells but stays optimal.
- *Greedy?* Uses only the heuristic: fast but not guaranteed shortest.
