package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a wall tile in the game.
 *
 * <p>Wall tiles are not walkable and act as obstacles for actors.
 */
public record WallTile() implements Tile {
  /**
   * Checks if this tile can be walked on by an actor.
   *
   * @return false, because wall tiles are not walkable
   */
  @Override
  public boolean isWalkable() {
    return false;
  }

  /**
   * Returns the type of this tile.
   *
   * @return TileType.WALL
   */
  @Override
  public TileType getTileType() {
    return TileType.WALL;
  }
}
