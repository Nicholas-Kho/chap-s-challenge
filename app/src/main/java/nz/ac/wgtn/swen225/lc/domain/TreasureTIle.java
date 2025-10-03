package nz.ac.wgtn.swen225.lc.domain;

record TreasureTile(boolean collected) {
  TreasureTile() {
    this(false);
  }

  public TrasureTile switchState() {
    GameController.incrementTreasuresCollected();
    return this(true);
  }
}
