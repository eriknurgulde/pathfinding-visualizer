# UML class diagrams (Mermaid)

Render on GitHub, or in IntelliJ with the Mermaid plugin.

## Algorithms: Strategy + Template Method + Factory
```mermaid
classDiagram
    class PathfindingAlgorithm {
        <<interface>>
        +getName() String
        +getDescription() String
        +search(Grid, SearchObserver) SearchResult
    }
    class AbstractSearch {
        <<abstract>>
        +search(Grid, SearchObserver) SearchResult  «final template»
        #resetFrontier()*
        #addToFrontier()*
        #pollFrontier()*
        #isFrontierEmpty()*
    }
    class PriorityQueueSearch
    PathfindingAlgorithm <|.. AbstractSearch
    AbstractSearch <|-- BfsSearch
    AbstractSearch <|-- DfsSearch
    AbstractSearch <|-- PriorityQueueSearch
    PriorityQueueSearch <|-- DijkstraSearch
    PriorityQueueSearch <|-- AStarSearch
    PriorityQueueSearch <|-- GreedySearch
    class AlgorithmFactory {
        +create(String) PathfindingAlgorithm
        +getNames() List~String~
    }
    AlgorithmFactory ..> PathfindingAlgorithm : creates
    PathfindingAlgorithm ..> SearchObserver : reports to
```

## Model + Observer + Command
```mermaid
classDiagram
    class Grid {
        -CellType[][] cells
        +setCell(Position, CellType)
        +copy() Grid
        +restore(Grid)
        +addListener(GridListener)
    }
    class GridListener {
        <<interface>>
        +gridChanged(Grid)
    }
    class Position {
        <<record>>
    }
    class CellType {
        <<enum>>
        EMPTY
        MUD
        WALL
    }
    Grid o-- CellType
    Grid ..> Position
    Grid --> "0..*" GridListener : notifies
    GridListener <|.. GridPanel
    class Command {
        <<interface>>
        +execute()
        +undo()
        +getName() String
    }
    Command <|.. PaintStrokeCommand
    Command <|.. SnapshotCommand
    CommandHistory o-- "0..*" Command : undo/redo stacks
    EditorController --> CommandHistory
    EditorController --> Grid
```

## Generators + I/O + Singleton
```mermaid
classDiagram
    class MazeGenerator { <<interface>> +getName() String +generate(Grid, Random) }
    class CorridorMazeGenerator { <<abstract>> +generate(Grid, Random) }
    MazeGenerator <|.. CorridorMazeGenerator
    MazeGenerator <|.. RandomObstaclesGenerator
    CorridorMazeGenerator <|-- BacktrackerGenerator
    CorridorMazeGenerator <|-- PrimGenerator
    class SettingsManager {
        -SettingsManager instance
        +getInstance() SettingsManager
    }
    class MazeFileManager { +load(Path)$ Grid +save(Grid, Path)$ }
    class HistoryManager { +append(RunRecord) +load() List~RunRecord~ }
    class RunRecord { <<record>> }
    HistoryManager ..> RunRecord
    FileController --> MazeFileManager
    FileController ..> InvalidMazeFormatException
    SimulationController --> HistoryManager
```

## GUI structure
```mermaid
classDiagram
    MainFrame *-- GridPanel
    MainFrame *-- ControlPanel
    MainFrame *-- StatusBar
    MainFrame --> EditorController
    MainFrame --> SimulationController
    MainFrame --> FileController
    MainFrame ..> StatsDialog
    MainFrame ..> RaceDialog
    MainFrame ..> NewGridDialog
    SimulationController *-- SearchWorker
    class SearchWorker { <<SwingWorker>> }
    RaceDialog *-- RaceWorker
    class RaceWorker { <<SwingWorker>> }
```
