package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a locked door tile in the game. A locked door can only be opened with a key of the
 * corresponding color.
 *
 * @author Daniel
 */
public record LockedDoorTile(KeyColor color) implements Tile {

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

  /**
   * Handles the event when Chap attempts to enter the locked door tile.
   *
   * <p>If Chap has the corresponding key, the door is unlocked and removed from the maze. If not,
   * an exception is thrown.
   *
   * @param chap The Chap instance attempting to enter the tile.
   * @param maze The maze containing the tile.
   * @throws IllegalArgumentException if Chap does not have the corresponding key.
   */
  @Override
  public void onEntry(Chap chap, Maze maze) {
    if (!chap.hasKey(color)) {
      throw new IllegalArgumentException("Door locked, Chap does not have key: " + color);
    }
    chap.useKey(color); // if you have this method
    maze.setTile(chap.nextPosition(chap.getDirection()), new EmptyTile());
  }
}
