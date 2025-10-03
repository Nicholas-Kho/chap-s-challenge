package nz.ac.wgtn.swen225.lc.domain;

record WallTile() implements Tile {

  @Override
  public boolean isWalkable() {
    return false;
  }
}
