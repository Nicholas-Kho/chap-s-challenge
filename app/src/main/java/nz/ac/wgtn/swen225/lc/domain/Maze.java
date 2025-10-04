package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;
import java.util.List;

/** Represents the maze in the game, consisting of a grid of tiles. */
public record Maze(List<List<Tile>> tiles) {
  public Maze {
    if (tiles == null || tiles.isEmpty()) {
      throw new IllegalArgumentException("Maze cannot be empty");
    }
  }

  /**
   * Gets the tile at the specified point in the maze.
   *
   * @param p The point representing the tile's position.
   * @return The tile at the specified position.
   * @throws IndexOutOfBoundsException if the point is out of maze bounds.
   */
  public Tile tile(Point p) throws IndexOutOfBoundsException {
    if (!isWithinBounds(p)) {
      throw new IndexOutOfBoundsException("Point out of maze bounds: " + p);
    }
    return tiles.get(p.y).get(p.x);
  }

  /**
   * Checks if the specified point is within the bounds of the maze.
   *
   * @param p The point to check.
   * @return true if the point is within bounds, false otherwise.
   */
  public boolean isWithinBounds(Point p) {
    return p.y >= 0 && p.y < tiles.size() && p.x >= 0 && p.x < tiles.get(0).size();
  }
}
