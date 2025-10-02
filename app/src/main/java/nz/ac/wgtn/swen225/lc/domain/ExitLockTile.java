package nz.ac.wgtn.swen225.lc.domain;

record ExitLockTile(boolean open) {
  ExitLockTile() {
    this(false);
  }
}
