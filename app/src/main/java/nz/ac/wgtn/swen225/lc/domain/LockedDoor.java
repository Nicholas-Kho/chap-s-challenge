package nz.ac.wgtn.swen225.lc.domain;

public class LockedDoor implements Tile {
  private final KeyColor color;

  public LockedDoor(KeyColor color) {
    this.color = color;
  }

  public KeyColor getColor() {
    return color;
  }

  @Override
  public boolean isWalkable() {
    return false;
  }

  @Override
  public TileType getTileType() {
    return TileType.LOCKED_DOOR;
  }
}
