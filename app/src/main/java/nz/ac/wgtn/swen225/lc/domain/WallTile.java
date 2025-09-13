package nz.ac.wgtn.swen225.lc.domain;

public class WallTile implements Tile {
  @Override
  public boolean isWalkable() {
    return false;
  }

  @Override
  public TileType getTileType() {
    return TileType.WALL;
  }
}
