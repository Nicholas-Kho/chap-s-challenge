package nz.ac.wgtn.swen225.lc.domain;

record WallTile() {

  @Override
  boolean isWalkable() {
    return false;
  }
}
