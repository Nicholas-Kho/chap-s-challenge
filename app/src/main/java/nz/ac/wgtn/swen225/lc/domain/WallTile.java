package nz.ac.wgtn.swen225.lc.domain;

/** Represents a wall tile in the game. A WallTile is a tile that cannot be walked on. */
public record WallTile() implements Tile {

  /**
   * Returns the string representation of the WallTile.
   *
   * @return a string representing the WallTile
   */
  @Override
  public boolean isWalkable() {
    return false;
  }
}
