package nz.ac.wgtn.swen225.lc.domain;

import java.util.List;

/**
 * Represents a tile in the game. A Tile is a part of the game world that can be occupied by actors
 * or objects.
 */
public sealed interface Tile
    permits EmptyTile,
        ExitLockTile,
        ExitTile,
        InfoTile,
        KeyTile,
        LockedDoorTile,
        TreasureTile,
        WallTile,
        LavaTile,
        TeleportTile {

  /**
   * Returns the character representation of the tile.
   *
   * @return the character representation of the tile
   */
  default boolean isWalkable() {
    return true;
  }

  /**
   * Switches the state of the tile. For example, a TreasureTile may switch to a collected state.
   *
   * @return the new state of the tile
   */
  default Tile switchState() {
    return this;
  }

  /**
   * Handles the action of stepping on the tile. This method can be overridden by specific tile
   * types to provide custom behavior.
   *
   * @param keys the list of keys held by the player
   * @param treasuresCollected the number of treasures collected by the player
   * @return a TileEffect representing the result of stepping on the tile
   */
  default TileEffect stepOn(List<Keys> keys, int treasuresCollected) {
    return TileEffect.NONE;
  }
}
