package nz.ac.wgtn.swen225.lc.domain;

public record LockedDoorTile(Keys key, boolean locked) implements Tile {

  @Override
  public boolean isWalkable() {
    return !locked;
  }

  public LockedDoorTile switchState() {
    return key().isCollected() ? new LockedDoorTile(key, true) : this;
  }
}
