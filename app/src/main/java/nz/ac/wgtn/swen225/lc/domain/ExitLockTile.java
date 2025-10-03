package nz.ac.wgtn.swen225.lc.domain;

record ExitLockTile(boolean open, int treasureAmount) implements Tile {
  ExitLockTile(int treasureAmount) {
    this(false, treasureAmount);
  }

  @Override
  public boolean isWalkable() {
    return open;
  }

  public ExitLockTile switchState() {
    return GameModel.treasuresCollected() == treasureAmount
        ? new ExitLockTile(true, treasureAmount)
        : this;
  }
}
