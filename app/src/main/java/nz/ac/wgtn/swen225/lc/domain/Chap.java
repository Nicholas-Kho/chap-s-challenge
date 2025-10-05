package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;

public record Chap(Point position) implements Actor {

  public Actor move(Point nextPos) {
    return new Chap(nextPos);
  }
}
