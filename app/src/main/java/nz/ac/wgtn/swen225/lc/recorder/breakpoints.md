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


# Renderer intermodule communication

| Class          | Method           | Line | Module                        |
|----------------|------------------|------|--------------------------------|
| RendererPanel  | renderTiles()    | 63   | Calls Domain's `Chap` + `Tile` |
| RendererPanel  | paintComponent() | 91   | Uses Domain's `Tile` state     |
| TileIcons      | getChapIcon()    | 57   | Uses Domain's `Direction`      |
| TileIcons      | getIcon()        | 73   | Uses Domain's `Tile` subclasses|
