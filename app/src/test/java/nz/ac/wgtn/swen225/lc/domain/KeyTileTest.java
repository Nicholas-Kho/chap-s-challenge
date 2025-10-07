package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class KeyTileTest {
  @Test
  void testKeyTileIsWalkable() {
    KeyTile keyTile = new KeyTile(false, Keys.RED);
    // Verify that the KeyTile is walkable
    assertTrue(keyTile.isWalkable());
  }
}
