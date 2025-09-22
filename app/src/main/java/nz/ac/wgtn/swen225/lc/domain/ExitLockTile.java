package nz.ac.wgtn.swen225.lc.domain;

/**
 * ExitLock tile that represents the exit that is locked until all treasures are collected.
 *
 * @author Daniel
 */
public record ExitLockTile() implements Tile {

  /** Indicates if all treasures have been collected. */
  static boolean collected = false;

  /** Resets the collected state to false, locking the exit again. */
  public void reset() {
    collected = false; // !!Call this when a new level is loaded!!
  }

  /** Marks that all treasures have been collected, making the exit lock walkable. */
  void allTreasureCollected() {
    collected = true;
  }

  /**
   * Checks if the exit lock is walkable.
   *
   * @return true if all treasures have been collected, false otherwise.
   */
  @Override
  public boolean isWalkable() {
    return collected;
  }

  /**
   * Returns the tile type of this tile.
   *
   * @return TileType.EXIT_LOCK
   */
  @Override
  public TileType getTileType() {
    return TileType.EXIT_LOCK;
  }
}
