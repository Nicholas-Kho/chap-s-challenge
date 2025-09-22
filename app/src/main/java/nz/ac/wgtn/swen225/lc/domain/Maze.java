package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;
import java.util.List;

/**
 * Represents the maze in the game, consisting of a grid of tiles.
 *
 * <p>The maze manages tile interactions, including movement, key collection, treasure collection,
 * and door unlocking.
 *
 * @author Daniel
 */
public class Maze {

  /** 2D grid of tiles representing the maze layout. */
  private final List<List<Tile>> tiles;

  /**
   * Constructs a Maze with the specified grid of tiles.
   *
   * @param tiles A 2D list representing the maze layout.
   * @throws IllegalArgumentException if the tiles list is null or empty.
   */
  public Maze(List<List<Tile>> tiles) {
    if (tiles == null || tiles.isEmpty()) {
      throw new IllegalArgumentException("Maze cannot be empty");
    }
    this.tiles = tiles;
  }

  /**
   * Gets the tile at the specified point in the maze.
   *
   * @param p The point representing the tile's position.
   * @return The tile at the specified position.
   * @throws IllegalArgumentException if the point is out of maze bounds.
   */
  public Tile getTile(Point p) {
    if (!inBounds(p)) {
      throw new IllegalArgumentException("Point out of maze bounds: " + p);
    }
    return tiles.get(p.y).get(p.x);
  }

  /**
   * Checks if the tile at the specified point is a wall.
   *
   * @param p The point representing the tile's position.
   * @return true if the tile is a wall, false otherwise.
   * @throws IllegalArgumentException if the point is out of maze bounds.
   */
  public boolean isWall(Point p) {
    return getTile(p).getTileType() == TileType.WALL;
  }

  /**
   * Checks if the specified point is within the bounds of the maze.
   *
   * @param p The point to check.
   * @return true if the point is within bounds, false otherwise.
   */
  private boolean inBounds(Point p) {
    return p.y >= 0 && p.y < tiles.size() && p.x >= 0 && p.x < tiles.get(0).size();
  }

  /**
   * Public method to check if a point is within the bounds of the maze.
   *
   * @param p The point to check.
   * @return true if the point is within bounds, false otherwise.
   */
  public boolean isWithinBounds(Point p) {
    return inBounds(p);
  }

  /**
   * Checks if all treasures in the maze have been collected.
   *
   * @return true if all treasures are collected, false otherwise.
   */
  public boolean allTreasuresCollected() {
    return tiles.stream()
        .flatMap(List::stream)
        .filter(t -> t instanceof TreasureTile)
        .allMatch(t -> ((TreasureTile) t).collected());
  }

  /**
   * Sets the tile at the specified point in the maze.
   *
   * @param p The point representing the tile's position.
   * @param tile The tile to set at the specified position.
   * @throws IllegalArgumentException if the point is out of maze bounds or tile is null.
   */
  public void setTile(Point p, Tile tile) {
    if (!inBounds(p)) {
      throw new IllegalArgumentException("Point out of maze bounds: " + p);
    }
    if (tile == null) {
      throw new IllegalArgumentException("Tile cannot be null");
    }
    tiles.get(p.y).set(p.x, tile);
  }

  /**
   * Moves Chap in the specified direction, handling tile interactions.
   *
   * @param chap The Chap character to move.
   * @param dir The direction to move Chap.
   * @throws IllegalArgumentException if the move is invalid (out of bounds, into walls, locked
   *     doors, etc.).
   */
  public void moveChap(Chap chap, Direction dir) {
    Point next = new Point(chap.getPosition());

    // Calculate next position based on direction
    switch (dir) {
      case UP -> next.translate(0, -1);
      case DOWN -> next.translate(0, 1);
      case LEFT -> next.translate(-1, 0);
      case RIGHT -> next.translate(1, 0);
    }

    // Precondition: must be in bounds
    if (!inBounds(next)) {
      throw new IllegalArgumentException("Chap cannot move out of maze bounds: " + next);
    }

    Tile nextTile = getTile(next);

    // Precondition: cannot walk into walls
    if (!nextTile.isWalkable()) {
      throw new IllegalArgumentException("Chap cannot move into " + nextTile.getTileType());
    }

    // Tile-specific interactions
    if (nextTile instanceof KeyTile keyTile) {
      chap.collectKey(keyTile.getColor());
      setTile(next, new EmptyTile()); // replace key with free tile
    } else if (nextTile instanceof TreasureTile treasureTile) {
      if (!treasureTile.collected()) {
        chap.collectTreasure();
        treasureTile.collect(); // mark as collected
        setTile(next, new EmptyTile()); // replace treasure with free tile
      }
    } else if (nextTile instanceof LockedDoorTile door) {
      if (!chap.hasKey(door.getColor())) {
        throw new IllegalArgumentException(
            "Door locked, Chap does not have key: " + door.getColor());
      }
      setTile(next, new EmptyTile()); // unlock the door
    } else if (nextTile instanceof InfoTile infoTile) {
      chap.displayMessage(infoTile.message());
    } else if (nextTile instanceof ExitLockTile exitLock) {
      if (!allTreasuresCollected()) {
        throw new IllegalArgumentException("Cannot pass, not all treasures collected");
      }
    }

    // Move Chap
    chap.setPosition(next);
  }
}
