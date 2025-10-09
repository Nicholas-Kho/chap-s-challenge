package nz.ac.wgtn.swen225.lc.domain;

import java.awt.*;

public record Spider(Point position, Point start, Point end, boolean movingToEnd) implements Actor {
  public Spider move() {
    if (position.equals(movingToEnd ? end : start)) {
      return new Spider(position, start, end, !movingToEnd);
    }
    int dx = Integer.compare((movingToEnd ? end.x : start.x), position.x);
    int dy = Integer.compare((movingToEnd ? end.y : start.y), position.y);
    Point newPos = new Point(position.x + dx, position.y + dy);
    return new Spider(newPos, start, end, movingToEnd);
  }
}
