package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a treasure tile in the game. When stepped on, it is marked as collected.
 *
 * @author Daniel
 */
public record TreasureTile(boolean collected) implements Tile {

  /** Constructs a TreasureTile with collected set to false. */
  public TreasureTile() {
    this(false);
  }

  /**
   * Collects the treasure on this tile, returning a new TreasureTile instance with collected set to
   * true.
   *
   * @return a new TreasureTile instance with collected set to true.
   */
  public TreasureTile collect() {
    return new TreasureTile(true);
  }

  /**
   * Indicates that the tile is walkable.
   *
   * @return true, as treasure tiles can be walked on.
   */
  @Override
  public boolean isWalkable() {
    return true;
  }

  /**
   * Returns the type of the tile.
   *
   * @return TileType.TREASURE, indicating this is a treasure tile.
   */
  @Override
  public TileType getTileType() {
    return TileType.TREASURE;
  }

  /**
   * Checks if the treasure has been collected.
   *
   * @return true if the treasure has been collected, false otherwise.
   */
  public boolean isCollected() {
    return collected;
  }

  /**
   * Handles the event when Chap enters this tile. If the treasure has not been collected, it
   * increments Chap's treasure count, marks the treasure as collected, and replaces this tile with
   * an EmptyTile in the maze.
   *
   * @param chap the Chap instance entering the tile.
   * @param maze the Maze instance containing this tile.
   */
  @Override
  public void onEntry(Chap chap, Maze maze) {
    if (!collected) {
      chap.collectTreasure();
      maze.setTile(chap.getPosition(), new EmptyTile());
    }
  }
}
