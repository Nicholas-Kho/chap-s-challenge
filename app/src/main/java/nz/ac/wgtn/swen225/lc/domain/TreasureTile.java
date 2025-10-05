package nz.ac.wgtn.swen225.lc.domain;

import java.util.List;

public record TreasureTile(boolean collected) implements Tile {
  public TreasureTile() {
    this(false);
  }

  @Override()
  public TreasureTile switchState() {
    return new TreasureTile(true);
  }

  @Override
  public TileEffect stepOn(List<Keys> keys, int treasuresCollected) {
    return !collected ? TileEffect.addTreasure() : TileEffect.NONE;
  }
}
