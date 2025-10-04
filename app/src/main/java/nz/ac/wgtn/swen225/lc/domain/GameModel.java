package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;
import java.util.EnumSet;
import java.util.List;

public class GameModel {
  private final GameState gameState;
  private Direction dir;

  public GameState gameState() {
    return gameState;
  }

  public void setDirection(Direction dir) {
    this.dir = dir;
  }

  public GameModel(Maze maze, List<Actor> actors) {
    gameState = new GameState(maze, actors, EnumSet.noneOf(Keys.class), 0);
  }

  public Chap getChap() throws AssertionError {
    return gameState.actors().stream()
        .filter(Chap.class::isInstance)
        .map(Chap.class::cast)
        .findFirst()
        .orElseThrow(() -> new AssertionError("No Chap Found"));
  }

  public GameState tick() {
    return nextState(gameState);
  }

  public GameState nextState(GameState old) {
    Maze maze = old.maze();
    List<Actor> actors = old.actors();
    EnumSet<Keys> keys = EnumSet.copyOf(old.keys());
    int treasures = old.treasures();

    Chap chap = getChap();

    Point nextPos =
        new Point(chap.position().x + dir.getPos().x, chap.position().y + dir.getPos().y);

    Tile nextTile = nextTile(maze, nextPos, chap.position());

    Point stepPos = step(chap, nextTile, nextPos);

    // Command pattern tile effect
    TileEffect effect = nextTile.stepOn(keys, treasures);
    treasures += effect.treasuresIncrement();
    if (effect.keyCollected() != null) keys.add(effect.keyCollected());

    Maze newMaze = changeMaze(nextTile, maze, keys, treasures);
    List<Actor> newActors = moveActors(actors, stepPos);

    // Consume key if all corresponding doors open.
    consumeKey(newMaze, keys);

    return new GameState(newMaze, newActors, keys, treasures);
  }

  private Tile nextTile(Maze maze, Point pos, Point chapPos) {
    try {
      return maze.tile(pos);
    } catch (IndexOutOfBoundsException e) {
      System.out.println("Out of bounds: " + e.getMessage());
      return maze.tile(chapPos);
    }
  }

  private Point step(Chap chap, Tile nextTile, Point nextPos) {
    return nextTile.isWalkable() ? nextPos : chap.position();
  }

  private List<Actor> moveActors(List<Actor> actors, Point stepPos) {
    return actors.stream().map(actor -> actor.move(stepPos)).toList();
  }

  private void consumeKey(Maze maze, EnumSet<Keys> keys) {
    keys.removeIf(
        key ->
            maze.tiles().stream()
                .flatMap(List::stream)
                .filter(tile -> tile instanceof LockedDoorTile l && l.key() == key)
                .allMatch(tile -> !((LockedDoorTile) tile).locked()));
  }

  public Maze changeMaze(Tile steppedTile, Maze maze, EnumSet<Keys> keys, int treasures) {
    return new Maze(
        maze.tiles().stream()
            .map(
                row ->
                    row.stream()
                        .map(tile -> changeTile(tile, steppedTile, keys, treasures))
                        .toList())
            .toList());
  }

  private Tile changeTile(Tile tile, Tile nextTile, EnumSet<Keys> keys, int treasures) {
    return switch (tile) {
      case LockedDoorTile l when tile.equals(nextTile) && keys.contains(l.key()) -> l.switchState();
      case ExitLockTile e when treasures >= e.treasureAmount() -> e.switchState();
      default -> tile.switchState();
    };
  }
}
