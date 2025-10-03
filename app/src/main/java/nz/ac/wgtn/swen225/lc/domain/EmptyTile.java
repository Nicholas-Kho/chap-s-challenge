package nz.ac.wgtn.swen225.lc.domain;

public record EmptyTile() implements Tile {
  @Override
  public Tile switchState() {
    return null;
  }
}
