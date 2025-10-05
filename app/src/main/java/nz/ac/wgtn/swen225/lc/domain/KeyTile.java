package nz.ac.wgtn.swen225.lc.domain;

import java.util.EnumSet;

public record KeyTile(boolean collected, Keys key) implements Tile {
  public KeyTile(Keys key) {
    this(false, key);
  }

  @Override
  public KeyTile switchState() {
    return new KeyTile(true, key);
  }

  @Override
  public TileEffect stepOn(EnumSet<Keys> keys, int treasuresCollected) {
    return !collected ? TileEffect.collectKey(key) : TileEffect.NONE;
  }
}
