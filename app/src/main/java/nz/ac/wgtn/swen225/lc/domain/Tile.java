package nz.ac.wgtn.swen225.lc.domain;

import java.util.List;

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

  default Tile switchState() {
    return this;
  }

  default TileEffect stepOn(List<Keys> keys, int treasuresCollected) {
    return TileEffect.NONE;
  }
}
