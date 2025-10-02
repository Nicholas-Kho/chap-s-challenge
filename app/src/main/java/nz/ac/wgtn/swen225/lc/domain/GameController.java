package nz.ac.wgtn.swen225.lc.domain;

public class GameController {
  private GameState gamestate;
  private int treasureAmount;
  private Direction dir;
  private int treasuresCollected;

  GameController(Maze maze, List<Actor> actors, int treasureAmount) {
    Keys.resetAll();
    this.treasureAmount = treasureAmount;
    gamestate = new GameState(maze, actors);
  }

  public void setDirection(Direction dir) {
    this.dir = dir;
  }

  GameState getGamestate() {
    return gamestate;
  }

  public void tick() {}

  public GameState nextState(GameState old) {
    Maze maze = old.maze();
    List<Actor> actors = old.actors();

    Chap chap;
    for (Actor actor : actors) {
      if (actor instanceof Chap c) {
        chap = c;
      }
    }
    Point chapPos = chap.position();
    Point nextPos = chapPos + dir.getPos();
    Tile currentTile = maze.getTile(chapPos);
    Tile nextTile = maze.getTile(nextPos);
    Tile stepTile;
    try {
      if (nextTile.isWalkable()) {
        stepTile = nextTile;
      } else {
        stepTile = currentTile;
        throw new IllegalArgumentException();
      }
    } catch (java.lang.Exception e) {
      System.out.println("Walked into an unwalkable tile: " + e.getMessage());
    }
    //
    //    Chap chap1 = new Chap(dir.p);
    return new GameState(recomputeMaze(nextTile, maze), actors);
  }

  public Maze recomputeMaze(Tile nextTile, Maze maze) {
    return maze.stream()
        .map(
            row ->
                row.stream()
                    .map(
                        tile ->
                            (switch (nextTile) {
                              case KeyTile k -> {
                                k.key().collect();
                                return new KeyTile(true);
                              }
                              case TreasureTile t -> {
                                treasuresCollected++;
                                return new TreasureTile(true);
                              }
                              case LockedDoorTile l ->
                                  l.key().collected() ? new LockedDoorTile(true) : l;
                              case ExitLockTile e ->
                                  treasuresCollected == treasureAmount ? new ExitLockTile(true) : e;
                            })));
  }
}
