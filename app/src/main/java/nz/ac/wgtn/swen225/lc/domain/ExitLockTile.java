package nz.ac.wgtn.swen225.lc.domain;

record ExitLockTile(boolean open, int treasureAmount) {
  ExitLockTile() {
    this(false);
  }

  @Override
  boolean isWalkable() {
    return open;
  }

  public ExitLockTile switchState() {
    return GameController.treasuresCollected() == treasureAmount ? this(true) : this;
  }
}
