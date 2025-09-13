package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ExitTileTest {
  @Test
  void testIsWalkable() {
    ExitTile exitTile = new ExitTile();
    assertTrue(exitTile.isWalkable(), "ExitTile should be walkable");
  }

  @Test
  void testGetTileType() {
    ExitTile exitTile = new ExitTile();
    assertEquals(TileType.EXIT, exitTile.getTileType(), "ExitTile should return TileType.EXIT");
  }
}
