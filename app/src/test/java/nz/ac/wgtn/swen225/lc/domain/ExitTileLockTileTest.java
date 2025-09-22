package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ExitTileLockTileTest {
  @Test
  public void testExitLockTileBehavior() {
    ExitLockTile exitLockTile = new ExitLockTile();

    // Initially, the exit lock should not be walkable
    assertFalse(exitLockTile.isWalkable(), "Exit lock should not be walkable initially");

    // Simulate collecting all treasures
    exitLockTile.allTreasureCollected();

    // Now, the exit lock should be walkable
    assertTrue(
        exitLockTile.isWalkable(), "Exit lock should be walkable after collecting all treasures");

    // Reset the exit lock state
    exitLockTile.reset();

    // After reset, the exit lock should not be walkable again
    assertFalse(exitLockTile.isWalkable(), "Exit lock should not be walkable after reset");
  }
}
