# Pathfinding & Maze Visualizer

A Java 17 Swing desktop app (OOP endterm project). Draw a maze on a grid, then watch
BFS, DFS, Dijkstra, A* and Greedy search find a path, race them against each other,
generate mazes, save/load them, undo/redo, and compare statistics.

## Features
- Paint walls and mud (cost 5), move start/end, right-click to erase. Undo/redo.
- 5 algorithms, animated with an adjustable speed. **Race mode** runs 2-5 side by side.
- 3 maze generators (Backtracker, Prim, random obstacles).
- Save/open `.maze` files, autosave with backup on exit, persistent settings.
- Run history in `data/history.csv`, shown in a sortable statistics table.

## Requirements
Java 17 (JDK) and Maven 3.9 (only for the command-line build).

## Run
- **IntelliJ:** open the folder, select `pathfinder.main.App`, press the green play button.
- **Command line:**
  ```
  mvn package
  java -jar target/pathfinding-visualizer-1.0.jar
  ```
  Run it from the project folder: all files are relative to `data/`.

## Test
`mvn test` runs the JUnit 5 tests (algorithms, command history, generators, file I/O, history CSV).

## Controls
| Action | How |
|---|---|
| Paint / erase | left / right mouse button (drag) |
| Move start / end | pick the Start/End tool (4/5), click a cell |
| Select tool (wall, mud, erase, start, end) | keys `1`-`5` |
| Run / Stop | `F5` / `Esc` |
| Undo / Redo | `Ctrl+Z` / `Ctrl+Y` |
| New / Open / Save | `Ctrl+N` / `Ctrl+O` / `Ctrl+S` |
| Race / Statistics | `Ctrl+R` / `Ctrl+T` |

## `.maze` file format
```
# comments only before the header
size 5 8
start 0 0
end 4 7
.~#.....      one row per line: . empty, ~ mud, # wall
...
```
Invalid files raise `InvalidMazeFormatException` with the line number.

## Project layout (`src/main/java/pathfinder/`)
`model` (data, Observer) | `algorithm` (Strategy, Template Method, Factory) | `command` (undo/redo) |
`generator` (maze generators) | `controller` (GUI logic, SwingWorker) | `view` (Swing) |
`io` (files, settings, log, history) | `exceptions` | `main`

See `docs/uml.md` (class diagram), `docs/requirements-checklist.md` and `docs/demo-cheatsheet.md`.
