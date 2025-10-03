package nz.ac.wgtn.swen225.lc.domain;

public class GameController {
  private GameState gamestate;
  private Direction dir;
  private static int treasuresCollected;

  GameController(Maze maze, List<Actor> actors) {
    Keys.resetAll();
    gamestate = new GameState(maze, actors);
  }

  public int getTreasuresCollected() {
    return treasuresCollected;
  }

  public void incrementTreasuresCollected() {
    treasuresCollected++;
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

    Chap chap = Actor.getChap(actors);
    Point chapPos = chap.position();
    Point nextPos = chapPos + dir.getPos();
    Tile currentTile = maze.getTile(chapPos);
    Tile nextTile = maze.getTile(nextPos);
    Point stepPos;
    try {
      if (nextTile.isWalkable()) {
        stepPos = nextPos;
      } else {
        stepPos = chapPos;
        throw new IllegalArgumentException();
      }
    } catch (java.lang.Exception e) {
      System.out.println("Walked into an unwalkable tile: " + e.getMessage());
    }

    return new GameState(recomputeMaze(nextTile, maze), recomputeActors(stepPos, actors));
  }

  public Actor recomputeActors(Point nextPos, List<Actor> actors) {
    return actors.stream()
        .map(
            actor ->
                switch (actor) {
                  case Chap c -> new Chap(nextPos);
                });
  }

  public Maze recomputeMaze(Tile nextTile, Maze maze) {
    // strategy pattern
    return maze.stream()
        .map(row -> row.stream().map(tile -> tile.equals(nextTile) ? tile.switchState() : tile));
  }
}
