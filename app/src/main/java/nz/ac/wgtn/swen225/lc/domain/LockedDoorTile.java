package nz.ac.wgtn.swen225.lc.domain;

public record LockedDoorTile(boolean locked, Keys key) implements Tile {
  public LockedDoorTile(Keys key) {
    this(true, key);
  }

  @Override
  public boolean isWalkable() {
    return !locked;
  }

  @Override
  public LockedDoorTile switchState() {
    return new LockedDoorTile(false, key);
  }
}
