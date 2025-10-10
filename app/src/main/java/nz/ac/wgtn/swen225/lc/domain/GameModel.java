package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

/**
 * The GameModel class represents the game state and logic for the maze game. It manages the current
 * state of the game, including the maze, actors, keys, and treasures, and provides methods to
 * update the game state based on player actions.
 */
public class GameModel {
  private Direction dir = Direction.NONE;

  /** used for drawing only */
  private Direction validDir = Direction.DOWN;

  /** Flag to check if chap has moved instantly this tick */
  private boolean instant = false;

  /** Store the instant move across ticks */
  private Direction instantDir = Direction.NONE;

  /** Sets the direction of Chap's movement. */
  public void setDirection(Direction dir) {
    this.dir = dir;
    if (dir != Direction.NONE) validDir = dir;
  }

  /** Sets whether Chap's movement is instant. */
  public void instant(boolean instant) {
    this.instant = instant;
  }

  /** Finds the other teleport tile with the same id as the one Chap stepped on. */
  private Point findOtherTeleport(Maze maze, TeleportTile current, Point currentPos) {
    for (int y = 0; y < maze.tiles().size(); y++) {
      for (int x = 0; x < maze.tiles().get(y).size(); x++) {
        Tile t = maze.tiles().get(y).get(x);
        if (t instanceof TeleportTile other
            && other.id() == current.id()
            && !(x == currentPos.x && y == currentPos.y)) {
          return new Point(x, y);
        }
      }
    }
    return null; // No pair found
  }

  /**
   * Computes the next state of the game based on the current state and whether a tick has occurred.
   *
   * @param old The current game state.
   * @param tick A boolean indicating whether a game tick has occurred.
   * @return The next game state after applying the player's actions and moving actors.
   */
  public GameState nextState(GameState old, boolean tick) {
    GameState chapState;
    Point chapTargetPos;

    // Only move Chap if NOT an instant move
    if (tick && instant) {
      dir = instantDir;
      chapState = old;
      chapTargetPos = old.getChap().position();
    } else {
      chapState = moveChap(old);
      chapTargetPos = chapState.getChap().position();
    }

    /* Move all actors (including Chap if not tick)
     * If tick is true, move all actors
     * If !tick, move only Chap
     */
    List<Actor> movedActors;
    movedActors = moveActors(chapState.actors(), chapTargetPos, tick);
    if (!tick) {
      instantDir = dir;
    } else {
      dir = Direction.NONE;
    }

    return new GameState(
        chapState.maze(), movedActors, chapState.keys(), dir, validDir, chapState.treasures());
  }

  /**
   * Moves Chap in the specified direction and updates the game state accordingly.
   *
   * @param old The current game state.
   * @return The updated game state after moving Chap.
   * @throws IllegalStateException if Chap steps on lava or collides with a spider, resulting in
   *     game over.
   */
  public GameState moveChap(GameState old) {
    Chap chap = old.getChap();
    Maze maze = old.maze();
    List<Keys> keys = new ArrayList<>(old.keys());
    int treasures = old.treasures();

    Point nextPos =
        new Point(chap.position().x + dir.getPos().x, chap.position().y + dir.getPos().y);
    Tile nextTile = nextTile(maze, nextPos, chap.position());

    if (nextTile instanceof TeleportTile teleport) {
      Point teleportTarget = findOtherTeleport(maze, teleport, nextPos);
      if (teleportTarget != null) {
        // Move one tile in the same direction after teleport
        Point exitPos =
            new Point(teleportTarget.x + dir.getPos().x, teleportTarget.y + dir.getPos().y);

        // Prevent out-of-bounds teleporting
        if (exitPos.y >= 0
            && exitPos.y < maze.tiles().size()
            && exitPos.x >= 0
            && exitPos.x < maze.tiles().get(exitPos.y).size()) {
          Tile exitTile = maze.tile(exitPos);
          if (exitTile.isWalkable()) {
            nextPos = exitPos;
            nextTile = exitTile;
          } else {
            // If the exit tile is blocked, stay on the teleport destination
            nextPos = teleportTarget;
            nextTile = maze.tile(teleportTarget);
          }
        } else {
          // If exiting would go outside maze bounds, stay on the teleport destination
          nextPos = teleportTarget;
          nextTile = maze.tile(teleportTarget);
        }
      }
    }

    TileEffect effect = nextTile.stepOn(keys, treasures);
    treasures += effect.treasuresIncrement();
    if (effect.keyCollected() != null) keys.add(effect.keyCollected());

    Maze updatedMaze = changeMaze(nextTile, maze, keys, treasures);
    Tile updatedTile = updatedMaze.tile(nextPos);
    Point finalPos = step(chap, updatedTile, nextPos);

    List<Actor> updatedActors =
        old.actors().stream().map(a -> (a instanceof Chap) ? chap.move(finalPos) : a).toList();

    // Spider collision check
    boolean spiderCollision =
        updatedActors.stream()
            .filter(a -> a instanceof Spider)
            .anyMatch(s -> ((Spider) s).position().equals(finalPos));

    return new GameState(updatedMaze, updatedActors, keys, dir, validDir, treasures);
  }

  public List<Actor> moveActors(List<Actor> actors, Point chapPos, boolean moveActors) {
    return actors.stream()
        .map(
            actor ->
                switch (actor) {
                  case Chap c -> c.move(chapPos);
                  case Spider s -> moveActors ? s.move() : s;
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

  /**
   * Checks if Chap has collided with a Spider or stepped on a LavaTile.
   *
   * @param state the current game state
   * @return true if Chap is on a LavaTile or a Spider's position, false otherwise
   */
  public boolean chapCollided(GameState state) {
    Chap chap = state.getChap();
    Point chapPos = chap.position();

    // Check Spider collision
    boolean hitSpider =
        state.actors().stream()
            .filter(a -> a instanceof Spider)
            .anyMatch(s -> ((Spider) s).position().equals(chapPos));

    // Check LavaTile collision
    Tile chapTile = state.maze().tile(chapPos);
    boolean onLava = chapTile instanceof LavaTile;

    return hitSpider || onLava;
  }
}
