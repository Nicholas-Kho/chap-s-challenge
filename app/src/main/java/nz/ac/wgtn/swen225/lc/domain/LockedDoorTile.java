package nz.ac.wgtn.swen225.lc.domain;

public record LockedDoorTile(boolean locked, Keys key) implements Tile {

  @Override
  public boolean isWalkable() {
    return !locked;
  }

  @Override
  public LockedDoorTile switchState() {
    return new LockedDoorTile(true, key);
  }
}
