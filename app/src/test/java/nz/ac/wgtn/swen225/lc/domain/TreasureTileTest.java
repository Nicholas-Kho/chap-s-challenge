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
  void testIsCollected() {
    TreasureTile tile = new TreasureTile();
    assertFalse(tile.isCollected(), "New TreasureTile should not be collected");

    TreasureTile collectedTile = tile.collect();
    assertTrue(collectedTile.isCollected(), "Collected TreasureTile should be marked as collected");
    assertFalse(tile.isCollected(), "Original TreasureTile should remain uncollected");
  }
}
