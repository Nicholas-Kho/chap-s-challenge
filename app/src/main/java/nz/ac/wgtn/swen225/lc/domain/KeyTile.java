package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a key tile in the game. A key tile can be walked over and has a specific color.
 *
 * @author Daniel
 */
public record KeyTile(KeyColor color) implements Tile {

  /** Static variable to track if the key has been collected. */
  private static boolean collected = false;

  /**
   * Constructs a KeyTile with the specified color.
   *
   * @param color The color of the key.
   */
  public KeyTile(KeyColor color) {
    this.color = color;
  }

  /**
   * Gets the color of the key.
   *
   * @return The color of the key.
   */
  public KeyColor getColor() {
    return color;
  }

  /**
   * Indicates whether the tile is walkable.
   *
   * @return true, as key tiles can be walked over.
   */
  @Override
  public boolean isWalkable() {
    return true;
  }

  /**
   * Returns the type of this tile.
   *
   * @return TileType.KEY
   */
  @Override
  public TileType getTileType() {
    return TileType.KEY;
  }

  @Override
  public void onEntry(Chap chap, Maze maze) {
    if (!collected) {
      chap.collectKey(color);
      collected = true;
      maze.setTile(chap.getPosition(), new EmptyTile());
    }
  }
}
