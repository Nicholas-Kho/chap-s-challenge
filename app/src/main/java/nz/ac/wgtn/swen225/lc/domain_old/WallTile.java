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

  /**
   * Handles the event when Chap attempts to enter this tile.
   *
   * <p>Since wall tiles are not walkable, this method throws an IllegalArgumentException.
   *
   * @param chap the Chap instance attempting to enter the tile
   * @param maze the Maze instance containing this tile
   * @throws IllegalArgumentException always, because Chap cannot walk into a wall
   */
  @Override
  public void onEntry(Chap chap, Maze maze) {
    throw new IllegalArgumentException("Cannot walk into wall");
  }
}
