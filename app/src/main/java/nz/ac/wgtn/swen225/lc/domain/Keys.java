package nz.ac.wgtn.swen225.lc.domain;

public enum Keys {
  RED,
  BLUE,
  GREEN,
  YELLOW;
  private boolean collected = false;

  public boolean isCollected() {
    return collected;
  }

  public void collect() {
    collected = true;
  }

  public static void resetAll() {
    for (Keys k : values()) {
      k.collected = false;
    }
  }
}
