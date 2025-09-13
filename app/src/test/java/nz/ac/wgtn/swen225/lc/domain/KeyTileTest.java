package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class KeyTileTest {

  @Test
  void testIsWalkable() {
    KeyTile tile = new KeyTile(KeyColor.GREEN);
    assertTrue(tile.isWalkable(), "KeyTile should be walkable");
  }

  @Test
  void testGetTileType() {
    KeyTile tile = new KeyTile(KeyColor.GREEN);
    assertEquals(TileType.KEY, tile.getTileType(), "KeyTile should return TileType.KEY");
  }

  @Test
  void testGetColor() {
    KeyTile tile = new KeyTile(KeyColor.RED);
    assertEquals(KeyColor.RED, tile.getColor(), "KeyTile should return the correct color");
  }
}
