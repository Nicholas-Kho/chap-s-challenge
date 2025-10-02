package nz.ac.wgtn.swen225.lc.domain;

record KeyTile(Key key, boolean collected) {
  KeyTile() {
    this(false);
  }
}
