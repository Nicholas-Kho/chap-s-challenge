package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;
import java.util.ArrayList;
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
    return getTile(p) instanceof WallTile;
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
   * Returns a snapshot of the maze layout as a list of lists of tiles.
   *
   * @return A defensive copy of the maze layout.
   */
  public List<ArrayList<Tile>> getLayoutSnapshot() {
    return tiles.stream().map(ArrayList::new).toList();
  }
}
