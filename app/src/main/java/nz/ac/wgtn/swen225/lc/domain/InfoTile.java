package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents an Info Tile in the game. Info Tiles are walkable and provide information to the
 * player.
 *
 * @author Daniel
 */
public record InfoTile(String message) implements Tile {

  /**
   * Checks if the tile is walkable.
   *
   * @return true as you can walk onto the info tile.
   */
  @Override
  public boolean isWalkable() {
    return true;
  }

  /**
   * Returns the type of this tile.
   *
   * @return TileType.INFO
   */
  @Override
  public TileType getTileType() {
    return TileType.INFO;
  }

  /**
   * Called when Chap enters the Info Tile. Displays the associated message to the player.
   *
   * @param chap the Chap instance entering the tile
   * @param maze the current Maze instance
   */
  @Override
  public void onEntry(Chap chap, Maze maze) {
    chap.displayMessage(message);
  }
}
