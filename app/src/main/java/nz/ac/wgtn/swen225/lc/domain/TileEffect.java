package nz.ac.wgtn.swen225.lc.domain;

/** Command pattern representing the effect of stepping on a tile */
public record TileEffect(int treasuresIncrement, Keys keyCollected) {

  public static final TileEffect NONE = new TileEffect(0, null);

  public static TileEffect addTreasure() {
    return new TileEffect(1, null);
  }

  public static TileEffect collectKey(Keys k) {
    assert k != null : "Key must not be null";
    return new TileEffect(0, k);
  }
}
