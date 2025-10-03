package nz.ac.wgtn.swen225.lc.domain;

public sealed interface Tile
    permits EmptyTile,
        ExitLockTile,
        ExitTile,
        InfoTile,
        KeyTile,
        LockedDoorTile,
        TreasureTile,
        WallTile {
  default boolean isWalkable() {
    return true;
  }

  Tile switchState();
}
