package nz.ac.wgtn.swen225.lc.domain;

record TreasureTile(boolean collected) implements Tile {
  TreasureTile() {
    this(false);
  }

  public TreasureTile switchState() {
    GameModel.incrementTreasuresCollected();
    return this(true);
  }
}
