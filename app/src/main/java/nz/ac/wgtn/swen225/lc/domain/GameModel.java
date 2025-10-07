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
  // The initial state of the game, including the maze and actors.
  private final GameState startState;
  private Direction dir = Direction.NONE;
  private Direction validDir = Direction.DOWN;

  /**
   * Returns the initial game state.
   *
   * @return The starting game state.
   */
  public GameState startState() {
    return startState;
  }

  /**
   * Returns the current direction of the player.
   *
   * @return The current direction.
   */
  public void setDirection(Direction dir) {
    this.dir = dir;
    if (dir != Direction.NONE) {
      validDir = dir;
    }
  }

  /**
   * Returns the valid direction for the player.
   *
   * @return The valid direction.
   */
  public GameModel(Maze maze, List<Actor> actors) {
    startState = new GameState(maze, actors, new ArrayList<>(), validDir, 0);
  }

  /**
   * Updates the game state based on the current direction and returns the next state.
   *
   * @param old The current game state.
   * @return The updated game state after applying the player's action.
   */
  public GameState nextState(GameState old) {
    Maze maze = old.maze();
    List<Actor> actors = old.actors();
    List<Keys> keys = new ArrayList<>(old.keys());
    int treasures = old.treasures();

    Chap chap = old.getChap();

    // Determine next position based on current direction
    Point nextPos =
        new Point(chap.position().x + dir.getPos().x, chap.position().y + dir.getPos().y);
    Tile nextTile = nextTile(maze, nextPos, chap.position());

    if (nextTile instanceof LavaTile) {
      System.out.println("You stepped on lava! Game Over!");
      throw new IllegalStateException("Game Over: Chap stepped on lava");
      // Change this to a proper game over handling in the future
    }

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

    Chap newChap =
        (Chap) newActors.stream().filter(a -> a instanceof Chap).findFirst().orElseThrow();

    boolean spiderCollision =
        newActors.stream()
            .filter(a -> a instanceof Spider)
            .anyMatch(s -> ((Spider) s).position().equals(newChap.position()));

    if (spiderCollision) {
      System.out.println("A spider got you! Game Over!");
      throw new IllegalStateException("Game Over: Chap collided with spider");
    }

    // Return new GameState
    return new GameState(updatedMaze, newActors, keys, validDir, treasures);
  }

  /**
   * Returns the current direction of the player.
   *
   * @return The current direction.
   */
  private Tile nextTile(Maze maze, Point pos, Point chapPos) {
    try {
      return maze.tile(pos);
    } catch (IndexOutOfBoundsException e) {
      System.out.println("Out of bounds: " + e.getMessage());
      return maze.tile(chapPos);
    }
  }

  /**
   * Determines the next position for the Chap based on the next tile.
   *
   * @param chap The current Chap actor.
   * @param nextTile The tile the Chap is trying to step onto.
   * @param nextPos The intended next position of the Chap.
   * @return The new position of the Chap after attempting to step onto the next tile.
   */
  private Point step(Chap chap, Tile nextTile, Point nextPos) {
    return nextTile.isWalkable() ? nextPos : chap.position();
  }

  /**
   * Moves all actors based on the current step position.
   *
   * @param actors The list of actors in the game.
   * @param stepPos The position to move the actors to.
   * @return A new list of actors with updated positions.
   */
  private List<Actor> moveActors(List<Actor> actors, Point stepPos) {
    return actors.stream()
        .map(
            actor ->
                switch (actor) {
                  case Chap c -> c.move(stepPos);
                  case Spider s -> s.move();
                  default -> actor;
                })
        .toList();
  }

  /**
   * Changes the maze based on the tile stepped on, updating locked doors and exit locks.
   *
   * @param steppedTile The tile that was stepped on.
   * @param maze The current maze.
   * @param keys The list of keys collected by the player.
   * @param treasures The number of treasures collected by the player.
   * @return A new Maze object with updated tiles based on the player's actions.
   */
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

  /**
   * Changes the state of a tile based on the player's actions, such as unlocking doors or
   * collecting treasures.
   *
   * @param tile The current tile.
   * @param nextTile The tile the player is trying to step onto.
   * @param keys The list of keys collected by the player.
   * @param treasures The number of treasures collected by the player.
   * @return The updated tile after applying the player's actions.
   */
  private Tile changeTile(Tile tile, Tile nextTile, List<Keys> keys, int treasures) {
    return switch (tile) {
      case LockedDoorTile l -> {
        if (tile == nextTile && l.locked() && keys.contains(l.key())) {
          keys.remove(l.key());
          yield l.switchState();
        } else {
          yield l;
        }
      }
      case ExitLockTile e -> (treasures >= e.treasureAmount()) ? e.switchState() : e;
      default -> tile == nextTile ? tile.switchState() : tile;
    };
  }
}
