package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;

/**
 * Represents the four cardinal directions and a NONE direction. Each direction is associated with a
 * Point that indicates the change in coordinates.
 */
public enum Direction {
  UP(new Point(0, -1)),
  DOWN(new Point(0, 1)),
  LEFT(new Point(-1, 0)),
  RIGHT(new Point(1, 0)),
  NONE(new Point(0, 0));

  /** The Point associated with the direction. */
  private final Point p;

  /**
   * Constructs a Direction with the specified Point.
   *
   * @param p the Point representing the direction
   */
  Direction(Point p) {
    this.p = p;
  }

  /**
   * Returns the Point associated with this direction.
   *
   * @return a new Point representing the direction
   */
  public Point getPos() {
    return new Point(p);
  }
}
