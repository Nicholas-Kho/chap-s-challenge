package nz.ac.wgtn.swen225.lc.domain;

public record ExitLockTile(boolean open, int treasureAmount) implements Tile {
  public ExitLockTile() {
    this(false, 0);
  }

  public ExitLockTile(int treasureAmount) {
    this(false, treasureAmount);
  }

  @Override
  public boolean isWalkable() {
    return open;
  }

  @Override
  public ExitLockTile switchState() {
    return new ExitLockTile(true, treasureAmount);
  }
}
