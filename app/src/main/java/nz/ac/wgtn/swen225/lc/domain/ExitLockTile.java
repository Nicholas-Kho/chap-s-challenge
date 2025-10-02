package nz.ac.wgtn.swen225.lc.domain;

record ExitLockTile(boolean open) {
  ExitLockTile() {
    this(false);
  }

  @Override
  boolean isWalkable() {
    return open;
  }
}
