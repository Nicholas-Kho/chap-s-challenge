package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class TreasureTileTest {
  @Test
  void testIsWalkable() {
    TreasureTile tile = new TreasureTile();
    assertTrue(tile.isWalkable(), "TreasureTile should be walkable");
  }

  @Test
  void testGetTileType() {
    TreasureTile tile = new TreasureTile();
    assertEquals(
        TileType.TREASURE, tile.getTileType(), "TreasureTile should return TileType.TREASURE");
  }

  @Test
  void testSteppedOnAndIsCollected() {
    TreasureTile tile = new TreasureTile();
    assertFalse(tile.isCollected(), "Treasure should not be collected initially");
    tile.steppedOn();
    assertTrue(tile.isCollected(), "Treasure should be collected after stepping on it");
  }
}
