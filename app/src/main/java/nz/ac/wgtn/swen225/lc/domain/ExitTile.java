package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents an exit tile in the game. The exit tile is walkable and signifies the level's end
 * point.
 *
 * @author Daniel
 */
public record ExitTile() implements Tile {
  /**
   * @return true since ExitTile is walkable.
   */
  @Override
  public boolean isWalkable() {
    return true;
  }

  /**
   * Gets the type of the tile, which is EXIT.
   *
   * @return TileType.EXIT
   */
  @Override
  public TileType getTileType() {
    return TileType.EXIT;
  }
}
