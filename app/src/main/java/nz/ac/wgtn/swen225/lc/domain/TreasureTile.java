package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a treasure tile in the game. When stepped on, it is marked as collected.
 *
 * @author Daniel
 */
public class TreasureTile implements Tile {
  /** Indicates whether the treasure has been collected. */
  private boolean collected;

  /** Constructs a TreasureTile with collected set to false. */
  public TreasureTile() {
    this.collected = false;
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

  /** Marks the treasure as collected when stepped on. */
  @Override
  public void steppedOn() {
    this.collected = true;
  }

  /**
   * Checks if the treasure has been collected.
   *
   * @return true if the treasure has been collected, false otherwise.
   */
  public boolean isCollected() {
    return collected;
  }
}
