package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a locked door tile in the game. A locked door can only be opened with a key of the
 * corresponding color.
 *
 * @author Daniel
 */
public class LockedDoorTile implements Tile {
  /** The color of the locked door, which determines which key can open it. */
  private final KeyColor color;

  /**
   * Constructs a LockedDoor with the specified color.
   *
   * @param color The color of the locked door.
   */
  public LockedDoorTile(KeyColor color) {
    this.color = color;
  }

  /**
   * Gets the color of the locked door.
   *
   * @return The color of the locked door.
   */
  public KeyColor getColor() {
    return color;
  }

  /** A locked door is not walkable until it is unlocked with the correct key. */
  @Override
  public boolean isWalkable() {
    return false;
  }

  /** Gets the type of the tile, which is LOCKED_DOOR. */
  @Override
  public TileType getTileType() {
    return TileType.LOCKED_DOOR;
  }
}
