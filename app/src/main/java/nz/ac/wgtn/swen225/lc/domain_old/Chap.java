package nz.ac.wgtn.swen225.lc.domain;

import java.awt.*;
import java.util.*;

/**
 * Represents the player character, Chap, in the game.
 *
 * <p>Chap can move around the maze, collect keys and treasures, and interact with doors.
 *
 * @author Daniel
 */
public class Chap {
  private Point position;
  private Direction direction;
  private final Map<KeyColor, Integer> keys = new EnumMap<>(KeyColor.class);
  private int treasuresCollected = 0;

  /**
   * Returns the direction Chap is currently facing.
   *
   * @return The current direction.
   */
  public Direction getDirection() {
    return direction;
  }

  /**
   * Sets the direction Chap is facing.
   *
   * @param dir The new direction.
   */
  public void setDirection(Direction dir) {
    this.direction = dir;
  }

  /**
   * Returns an unmodifiable view of the keys currently held by Chap.
   *
   * @return A set of KeyColor representing the keys held.
   */
  public Map<KeyColor, Integer> getKeys() {
    return Collections.unmodifiableMap(keys);
  }

  /**
   * Calculates the next position based on the current position and the given direction.
   *
   * @param dir The direction to move.
   * @return The next position as a Point.
   */
  public Point nextPosition(Direction dir) {
    Point next = new Point(position);
    switch (dir) {
      case UP -> next.translate(0, -1);
      case DOWN -> next.translate(0, 1);
      case LEFT -> next.translate(-1, 0);
      case RIGHT -> next.translate(1, 0);
    }
    return next;
  }

  public Chap(Point start) {
    this.position = start;
  }

  public Point getPosition() {
    return position;
  }

  public void setPosition(Point position) {
    this.position = position;
  }

  public void collectKey(KeyColor color) {
    keys.put(color, keys.getOrDefault(color, 0) + 1);
  }

  public boolean hasKey(KeyColor color) {
    return keys.getOrDefault(color, 0) > 0;
  }

  public void collectTreasure() {
    treasuresCollected++;
  }

  public int getTreasuresCollected() {
    return treasuresCollected;
  }

  public void displayMessage(String message) {}

  public void useKey(KeyColor color) {
    int count = keys.getOrDefault(color, 0);
    if (count <= 0) {
      throw new IllegalStateException("Chap does not have key: " + color);
    }
    if (count == 1) {
      keys.remove(color); // last one → remove entry
    } else {
      keys.put(color, count - 1);
    }
  }
}
