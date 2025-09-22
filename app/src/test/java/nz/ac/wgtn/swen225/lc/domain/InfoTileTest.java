package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class InfoTileTest {
  @Test
  void testIsWalkable() {
    InfoTile tile = new InfoTile("Hi there!");
    assertTrue(tile.isWalkable(), "InfoTile should be walkable");
  }

  @Test
  void testGetTileType() {
    InfoTile tile = new InfoTile("Hi there!");
    assertEquals(TileType.INFO, tile.getTileType(), "InfoTile should return TileType.INFO");
  }
}
