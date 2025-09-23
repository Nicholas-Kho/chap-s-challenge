package nz.ac.wgtn.swen225.lc.domain;

public interface Tile {
  boolean isWalkable();

  default void steppedOn() {
    // Default implementation does nothing
  }

  TileType getTileType();

  default void onEntry(Chap chap, Maze maze) {
    // Default implementation does nothing
  }

  default void onExit() {
    // Default implementation does nothing
  }
}
