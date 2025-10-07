package nz.ac.wgtn.swen225.lc.domain;

/** Command pattern representing the effect of stepping on a tile */
public record TileEffect(int treasuresIncrement, Keys keyCollected) {
  /**
   * Returns true if this effect is a treasure increment.
   *
   * @return true if this effect is a treasure increment
   */
  public static final TileEffect NONE = new TileEffect(0, null);

  /**
   * Returns true if this effect is a key collection.
   *
   * @return true if this effect is a key collection
   */
  public static TileEffect addTreasure() {
    return new TileEffect(1, null);
  }

  /**
   * Returns a TileEffect that represents collecting a key.
   *
   * @param k the key to be collected
   * @return a TileEffect representing the collection of the specified key
   */
  public static TileEffect collectKey(Keys k) {
    assert k != null : "Key must not be null";
    return new TileEffect(0, k);
  }
}
