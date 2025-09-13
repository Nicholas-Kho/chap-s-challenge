package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ExitTileLockTileTest {

  @Test
  void testIsWalkableBeforeCollectingTreasure() {
    ExitLockTile exitLockTile = new ExitLockTile();
    assertFalse(
        exitLockTile.isWalkable(),
        "ExitLock should not be walkable before collecting all treasures");
  }

  @Test
  void testIsWalkableAfterCollectingTreasure() {
    ExitLockTile exitLockTile = new ExitLockTile();
    exitLockTile.allTreasureCollected();
    assertTrue(
        exitLockTile.isWalkable(), "ExitLock should be walkable after collecting all treasures");
  }

  @Test
  void testGetTileType() {
    ExitLockTile exitLockTile = new ExitLockTile();
    assertEquals(
        TileType.EXIT_LOCK,
        exitLockTile.getTileType(),
        "ExitLock should return TileType.EXIT_LOCK");
  }
}
