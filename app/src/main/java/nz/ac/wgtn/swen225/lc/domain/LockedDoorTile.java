package nz.ac.wgtn.swen225.lc.domain;

public record LockedDoorTile(boolean locked, Keys key) implements Tile {
  /**
   * Constructs a LockedDoorTile with the specified locked state and key.
   *
   * @param key the key required to unlock the door
   */
  public LockedDoorTile(Keys key) {
    this(true, key);
  }

  /** Constructs a LockedDoorTile with the specified locked state and key. */
  @Override
  public boolean isWalkable() {
    return !locked;
  }

  /**
   * Switches the state of the locked door tile to unlocked.
   *
   * @return a new LockedDoorTile with the locked state set to false
   */
  @Override
  public LockedDoorTile switchState() {
    return new LockedDoorTile(false, key);
  }
}
