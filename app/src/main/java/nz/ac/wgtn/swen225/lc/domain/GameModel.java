package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class GameModel {
  private final GameState startState;
  private Direction dir = Direction.NONE;

  /** used for drawing only */
  private Direction validDir = Direction.DOWN;

  /** Flag to check if chap has moved instantly this tick */
  private boolean instant = false;

  /** Store the instant move across ticks */
  private Direction instantDir = Direction.NONE;

  public GameModel(Maze maze, List<Actor> actors) {
    startState = new GameState(maze, actors, new ArrayList<>(), dir, validDir, 0);
  }

  public GameState startState() {
    return startState;
  }

  public void setDirection(Direction dir) {
    this.dir = dir;
    if (dir != Direction.NONE) validDir = dir;
  }

  public void instant(boolean instant) {
    this.instant = instant;
  }

  public GameState nextState(GameState old, boolean tick) {
    GameState chapState;
    Point chapTargetPos;

    // Only move Chap if NOT an instant move
    if (tick && instant) {
      dir = instantDir;
      // Instant move: Chap doesn't move this tick
      chapState = old;
      chapTargetPos = old.getChap().position();
    } else {
      // Normal case: move Chap
      chapState = moveChap(old);
      chapTargetPos = chapState.getChap().position();
    }

    // Move actors based on the appropriate position
    List<Actor> movedActors;
    if (tick) {
      movedActors = moveActors(chapState.actors(), chapTargetPos);
    } else {
      // Non-tick instant move: only move Chap
      instantDir = dir;
      movedActors = moveActors(List.of(chapState.getChap()), chapTargetPos);
    }

    return new GameState(
        chapState.maze(), movedActors, chapState.keys(), dir, validDir, chapState.treasures());
  }

  /** Moves Chap and updates the Maze, keys, and treasures. */
  public GameState moveChap(GameState old) {
    Chap chap = old.getChap();
    Maze maze = old.maze();
    List<Keys> keys = new ArrayList<>(old.keys());
    int treasures = old.treasures();

    // 1. Determine next position
    Point nextPos =
        new Point(chap.position().x + dir.getPos().x, chap.position().y + dir.getPos().y);

    // 2. Get the tile at next position
    Tile nextTile = nextTile(maze, nextPos, chap.position());

    // 3. Apply tile effects
    TileEffect effect = nextTile.stepOn(keys, treasures);
    treasures += effect.treasuresIncrement();
    if (effect.keyCollected() != null) keys.add(effect.keyCollected());

    // 4. Update maze based on effects
    Maze updatedMaze = changeMaze(nextTile, maze, keys, treasures);

    // 5. Determine final Chap position
    Tile updatedTile = updatedMaze.tile(nextPos);
    Point finalPos = step(chap, updatedTile, nextPos);

    // 6. Return new intermediate GameState (Chap moved, actors not yet updated)
    List<Actor> updatedActors =
        old.actors().stream().map(a -> (a instanceof Chap) ? chap.move(finalPos) : a).toList();

    return new GameState(updatedMaze, updatedActors, keys, dir, validDir, treasures);
  }

  public List<Actor> moveActors(List<Actor> actors, Point chapPos) {
    return actors.stream()
        .map(
            actor ->
                switch (actor) {
                  case Chap c -> c.move(chapPos);
                  default -> actor;
                })
        .toList();
  }

  public Maze changeMaze(Tile steppedTile, Maze maze, List<Keys> keys, int treasures) {
    return new Maze(
        maze.tiles().stream()
            .map(
                row ->
                    row.stream()
                        .map(tile -> changeTile(tile, steppedTile, keys, treasures))
                        .toList())
            .toList());
  }

  private Tile changeTile(Tile tile, Tile steppedTile, List<Keys> keys, int treasures) {
    return switch (tile) {
      case LockedDoorTile l -> {
        if (tile == steppedTile && l.locked() && keys.contains(l.key())) {
          keys.remove(l.key());
          yield l.switchState();
        } else yield l;
      }
      case ExitLockTile e -> (treasures >= e.treasureAmount()) ? e.switchState() : e;
      default -> tile == steppedTile ? tile.switchState() : tile;
    };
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
}
