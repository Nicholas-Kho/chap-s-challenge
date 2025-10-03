package nz.ac.wgtn.swen225.lc.domain;

public record KeyTile(Keys key, boolean collected) implements Tile {
  KeyTile(Keys key) {
    this(key, false);
  }

  public KeyTile switchState() {
    key.collect();
    return new KeyTile(key, true);
  }
}
