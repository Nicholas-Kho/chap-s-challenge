package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class WallTileTest {

  @Test
  public void testWallTile() {
    WallTile wallTile = new WallTile();

    // Check if the tile is not walkable
    assertFalse(wallTile.isWalkable(), "Wall tile should not be walkable");
  }
}
