package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;

public enum Direction {
  UP(new Point(0, -1)),
  DOWN(new Point(0, 1)),
  LEFT(new Point(-1, 0)),
  RIGHT(new Point(1, 0)),
  NONE(new Point(0, 0));

  private final Point p;

  Direction(Point p) {
    this.p = p;
  }

  public Point getPos() {
    return new Point(p);
  }
}
