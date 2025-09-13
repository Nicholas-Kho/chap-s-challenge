package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class WallTileTest {
  @Test
  void testIsWalkable() {
    WallTile tile = new WallTile();
    assertFalse(tile.isWalkable(), "WallTile should not be walkable");
  }

  @Test
  void testGetTileType() {
    WallTile tile = new WallTile();
    assertEquals(TileType.WALL, tile.getTileType(), "WallTile should return TileType.WALL");
  }
}
