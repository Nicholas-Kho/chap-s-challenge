package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;

/* * Represents a Chap in the game.
 * A Chap is an actor that can move around the game world.
 */
public record Chap(Point position) implements Actor {
  /**
   * Returns the position of the Chap.
   *
   * @return the new position of the Chap
   */
  public Actor move(Point nextPos) {
    return new Chap(nextPos);
  }
}
