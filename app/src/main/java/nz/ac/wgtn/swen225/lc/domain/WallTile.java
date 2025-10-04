package nz.ac.wgtn.swen225.lc.domain;

public record WallTile() implements Tile {

  @Override
  public boolean isWalkable() {
    return false;
  }
}
