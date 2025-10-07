package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class TreasureTileTest {
  @Test
  public void testTreasureTile() {
    TreasureTile treasureTile = new TreasureTile(false);

    // Initially walkable
    assertTrue(treasureTile.isWalkable(), "Treasure tile should be walkable");

    // When switched, it should become collected
    TreasureTile switchedTile = treasureTile.switchState();
    assertNotEquals(
        treasureTile, switchedTile, "Switching state should produce a new collected tile");
    assertTrue(switchedTile.collected(), "Tile should now be collected");
  }
}
