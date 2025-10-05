package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;
import java.util.EnumSet;
import java.util.List;

public class GameModel {
  private final GameState startState;
  private Direction dir = Direction.NONE;
  private Direction validDir = Direction.DOWN;

  public GameState startState() {
    return startState;
  }

  public void setDirection(Direction dir) {
    this.dir = dir;
    if (dir != Direction.NONE) {
      validDir = dir;
    }
  }

  public GameModel(Maze maze, List<Actor> actors) {
    startState = new GameState(maze, actors, EnumSet.noneOf(Keys.class), validDir, 0);
  }

  public GameState nextState(GameState old) {
    Maze maze = old.maze();
    List<Actor> actors = old.actors();
    EnumSet<Keys> keys = EnumSet.copyOf(old.keys());
    int treasures = old.treasures();

    Chap chap = old.getChap();

    // Determine next position based on current direction
    Point nextPos =
        new Point(chap.position().x + dir.getPos().x, chap.position().y + dir.getPos().y);
    Tile nextTile = nextTile(maze, nextPos, chap.position());

    // Step on tile to apply effects (collect keys/treasures)
    TileEffect effect = nextTile.stepOn(keys, treasures);
    treasures += effect.treasuresIncrement();
    if (effect.keyCollected() != null) keys.add(effect.keyCollected());

    // Immediately update maze (unlock doors, collect treasures/keys)
    Maze updatedMaze = changeMaze(nextTile, maze, keys, treasures);

    // fetch the tile at nextPos after maze update
    Tile updatedTile = updatedMaze.tile(nextPos);

    // Determine Chap's new position based on updated tile walkability
    Point stepPos = step(chap, updatedTile, nextPos);

    // Move actors (Chap and others)
    List<Actor> newActors = moveActors(actors, stepPos);

    // Remove keys that are no longer needed (all corresponding doors unlocked)
    consumeKey(updatedMaze, keys);

    // Return new GameState
    return new GameState(updatedMaze, newActors, keys, validDir, treasures);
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
    return actors.stream()
        .map(
            actor ->
                switch (actor) {
                  case Chap c -> c.move(stepPos);
                  default -> actor;
                })
        .toList();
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
      case LockedDoorTile l -> (tile == nextTile && keys.contains(l.key())) ? l.switchState() : l;
      case ExitLockTile e -> (treasures >= e.treasureAmount()) ? e.switchState() : e;
      default -> tile == nextTile ? tile.switchState() : tile;
    };
  }
}
