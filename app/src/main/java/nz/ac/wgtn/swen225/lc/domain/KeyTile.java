package nz.ac.wgtn.swen225.lc.domain;

import java.util.List;

/**
 * Represents a KeyTile in the game, which can be collected by the player. A KeyTile is associated
 * with a specific key type and can be collected once.
 */
public record KeyTile(boolean collected, Keys key) implements Tile {

  /**
   * Creates a KeyTile with the specified key and collected state.
   *
   * @param key the key associated with this tile
   */
  public KeyTile(Keys key) {
    this(false, key);
  }

  /**
   * Checks if the KeyTile is walkable.
   *
   * @return true if the KeyTile can be walked on, false otherwise
   */
  @Override
  public KeyTile switchState() {
    return new KeyTile(true, key);
  }

  /**
   * Handles the action when a player steps on the KeyTile. If the tile has not been collected, it
   * allows the player to collect the key.
   *
   * @param keys the list of keys currently held by the player
   * @param treasuresCollected the number of treasures collected by the player
   * @return a TileEffect indicating whether a key was collected or not
   */
  @Override
  public TileEffect stepOn(List<Keys> keys, int treasuresCollected) {
    return !collected ? TileEffect.collectKey(key) : TileEffect.NONE;
  }
}
