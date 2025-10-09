package nz.ac.wgtn.swen225.lc.domain;

import java.util.List;

/**
 * Represents a treasure tile in the game. A TreasureTile is a tile that can be collected by the
 * player. It keeps track of whether it has been collected or not.
 */
public record TreasureTile(boolean collected) implements Tile {
  /** Creates a new TreasureTile. */
  public TreasureTile() {
    this(false);
  }

  /**
   * Checks if the TreasureTile is walkable.
   *
   * @return a new TreasureTile with the collected state set to true
   */
  @Override()
  public TreasureTile switchState() {
    return new TreasureTile(true);
  }

  /**
   * Handles the action when a player steps on the TreasureTile. If the tile has not been collected,
   * it allows the player to collect the treasure.
   *
   * @param keys the list of keys currently held by the player
   * @param treasuresCollected the number of treasures collected by the player
   * @return a TileEffect indicating whether a treasure was collected or not
   */
  @Override
  public TileEffect stepOn(List<Keys> keys, int treasuresCollected) {
    return !collected ? TileEffect.addTreasure() : TileEffect.NONE;
  }
}
