package nz.ac.wgtn.swen225.lc.domain;

record KeyTile(Key key, boolean collected) {
  KeyTile() {
    this(key, false);
  }

  public KeyTile switchState() {
    key.collect();
    return this(key, true);
  }
}
