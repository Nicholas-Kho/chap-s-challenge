package nz.ac.wgtn.swen225.lc.domain;

import java.awt.*;
import java.util.HashSet;
import java.util.Set;

public class Chap {
  private Point position;
  private final Set<KeyColor> keys = new HashSet<>();
  private int treasuresCollected = 0;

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
    keys.add(color);
  }

  public boolean hasKey(KeyColor color) {
    return keys.contains(color);
  }

  public void collectTreasure() {
    treasuresCollected++;
  }

  public int getTreasuresCollected() {
    return treasuresCollected;
  }

  public void displayMessage(String message) {}
}
