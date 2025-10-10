package nz.ac.wgtn.swen225.lc.domain;

import java.awt.*;

/**
 * @param position
 * @param start
 * @param end
 * @param movingToEnd
 * @param direction
 */
public record Spider(
    Point position, Point start, Point end, boolean movingToEnd, Direction direction)
    implements Actor {

  public Spider(Point position, Point start, Point end, boolean movingToEnd) {
    this(position, start, end, movingToEnd, Direction.NONE);
  }

  /**
   * @return returns a new spider with the direction it's moving in
   */
  public Spider move() {
    if (position.equals(movingToEnd ? end : start)) {
      // Reverse direction
      return new Spider(position, start, end, !movingToEnd, direction);
    }
    int dx = Integer.compare((movingToEnd ? end.x : start.x), position.x);
    int dy = Integer.compare((movingToEnd ? end.y : start.y), position.y);
    Point newPos = new Point(position.x + dx, position.y + dy);
    Direction newDir;
    if (dx > 0) newDir = Direction.RIGHT;
    else if (dx < 0) newDir = Direction.LEFT;
    else if (dy > 0) newDir = Direction.DOWN;
    else if (dy < 0) newDir = Direction.UP;
    else newDir = direction;
    return new Spider(newPos, start, end, movingToEnd, newDir);
  }
}
