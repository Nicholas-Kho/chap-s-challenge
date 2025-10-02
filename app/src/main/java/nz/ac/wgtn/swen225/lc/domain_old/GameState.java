package nz.ac.wgtn.swen225.lc.domain;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GameState {
  private final Maze maze;
  private final Chap chap;

  public GameState(Maze maze, Chap chap) {
    this.maze = maze;
    this.chap = chap;
  }

  // GameState state = new GameState(maze, chap);
  // renderer.render(state);

  /** Returns a snapshot of the maze layout (list of lists of tiles). */
  public List<ArrayList<Tile>> getMazeLayout() {
    return maze.getLayoutSnapshot();
  }

  /** Returns Chap’s current position. */
  public Point getChapPosition() {
    return chap.getPosition();
  }

  /** Returns Chap’s facing direction. */
  public Direction getChapDirection() {
    return chap.getDirection();
  }

  /** Returns treasures collected so far. */
  public int getCollectedTreasures() {
    return chap.getTreasuresCollected();
  }

  /** For the renderer to highlight keys/tokens. */
  public Map<KeyColor, Integer> getChapKeys() {
    return chap.getKeys();
  }

  public Maze getMaze() {
    return maze;
  }

  public Chap getChap() {
    return chap;
  }
}
