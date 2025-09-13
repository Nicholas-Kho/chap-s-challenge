package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EmptyTileTest {

  @Test
  void testIsWalkable() {
    EmptyTile tile = new EmptyTile();
    assertTrue(tile.isWalkable(), "EmptyTile should be walkable");
  }

  @Test
  void testGetTileType() {
    EmptyTile tile = new EmptyTile();
    assertEquals(TileType.EMPTY, tile.getTileType(), "EmptyTile should return TileType.EMPTY");
  }
}
