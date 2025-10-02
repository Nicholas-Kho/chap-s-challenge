package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents a tile that is empty.
 *
 * <p>Actors (like Chap) can freely move onto this tile.
 */
public class EmptyTile implements Tile {

  /**
   * Checks if this tile can be walked on by an actor.
   *
   * @return true, because empty tiles are walkable
   */
  @Override
  public boolean isWalkable() {
    return true;
  }

  /**
   * Returns the type of this tile.
   *
   * @return TileType.EMPTY
   */
  @Override
  public TileType getTileType() {
    return TileType.EMPTY;
  }
}
