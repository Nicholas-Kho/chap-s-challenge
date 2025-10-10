  # Recorder intermodule communication

  | Class      | Method                      | Line | Module                         |
  |------------|-----------------------------|------|--------------------------------|
  | `Recorder` | `recordMove()`              | 83   | Called by `App`'s `GameState`  |
  | `Recorder` | `writeCurrentMoveHistory()` | 93   | Called by `App`'s `GameState`  |
  | `Recorder` | `readJsonHistory()`         | 113  | Called by `App`'s `GameState`  |


  # App intermodule communication
  | Class          | Contents                                                       | Line | Module                                             |
  |----------------|----------------------------------------------------------------|------|----------------------------------------------------|
  | `AppGameState` | `private Recorder recorder = new Recorder(1, new TimerMock());` | 21   | Communicates with `Recorder`                       |
  | `AppGameState` | `final List<List<Tile>> grid = GsonMazeLoader.loadMaze(level);` | 46   | Loads Maze from `Persistency` module               |
  | `AppGameState` | `state = new GameState(new Maze(grid), new Chap(start));`      | 48   | Create a new gameState with `Domain`'s maze & chap |
  | `AppGameState` | `state.getMaze().moveChap(state.getChap(), dir);`              | 70   | Attempt to move Chap                               |
  | `AppGameState` | `recorder.recordMove(state.getMaze(), 0, state.getChap());`    | 71   | Saves the Maze state and tick into `Recorder`      |
   | `AppGameState` | `panel.refresh();`                                             | 72   | Refreshes the `Renderer` module                    |


  # Domain intermodule communication
  | Class          | Method     | Line | Module                         |
  |----------------|------------|------|--------------------------------|
   | GsonMazeLoader | loadMaze() | 19   | Used by `App` to load the Maze |
 | `Chap`         | `useKey`                | 93   | Communicates with `DoorTile`              |
 | `ExitLockTile` | `onEntry`               | 51   | Communicates with `Chap` & `Maze`         |
 | `ExitLockTile` | `isWalkable`            | 29   | Communicates with `Maze` / `Chap`         |
 | `ExitLockTile` | `allTreasureCollected`  | 19   | Communicates with `Maze` / `GameState`    |
 | `GameState`    | `constructor`           | 12   | Receives `Maze` & `Chap`                  |
 | `GameState`    | `getMazeLayout`         | 21   | Communicates with `Maze`                  |
 | `GameState`    | `getChapKeys`           | 41   | Communicates with `Chap`                  |
 | `Maze`         | `moveChap`              | 126  | Communicates with `Chap` & `Tile` modules |
 | `Maze`         | `getTile`               | 40   | Communicates with `Tile` modules          |
 | `Maze`         | `allTreasuresCollected` | 83   | Communicates with `TreasureTile` modules  |

  # Fuzz intermodule communication
  | Class           | Line | Action / Description                                                                 | Code Snippet                                           | Module |
  |-----------------|------|--------------------------------------------------------------------------------------|--------------------------------------------------------|--------|
  | AppGameState    | 44   | Test to move Chap in random directions.                                              | `gameState.move(dir);`                                 | app    |
  | Direction       | 41   | Makes Chap move in a random motion by randomly setting dir to different indexes.     | `directions[random.nextInt(directions.length)];`      | domain |
  | AppStateManager | 18   | Makes a new AtomicReference of AppStateManager                                      | `AtomicReference<AppStateManager> panelRef = new AtomicReference<>();` | app    |
  | AppPanel        | 19   | Makes a new AtomicReference of AppPanel                                             | `AtomicReference<AppStateManager> managerRef = new AtomicReference<>();` | app    |

  # Renderer intermodule communication

  | Class          | Method           | Line | Module                        |
  |----------------|------------------|------|--------------------------------|
  | RendererPanel  | renderTiles()    | 63   | Calls Domain's `Chap` + `Tile` |
  | RendererPanel  | paintComponent() | 91   | Uses Domain's `Tile` state     |
  | TileIcons      | getChapIcon()    | 57   | Uses Domain's `Direction`      |
  | TileIcons      | getIcon()        | 73   | Uses Domain's `Tile` subclasses|
