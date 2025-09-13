package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ExitLockTileTest {

  @Test
  void testIsWalkableBeforeCollectingTreasure() {
    ExitLock exitLock = new ExitLock();
    assertFalse(
        exitLock.isWalkable(), "ExitLock should not be walkable before collecting all treasures");
  }

  @Test
  void testIsWalkableAfterCollectingTreasure() {
    ExitLock exitLock = new ExitLock();
    exitLock.allTreasureCollected();
    assertTrue(exitLock.isWalkable(), "ExitLock should be walkable after collecting all treasures");
  }

  @Test
  void testGetTileType() {
    ExitLock exitLock = new ExitLock();
    assertEquals(
        TileType.EXIT_LOCK, exitLock.getTileType(), "ExitLock should return TileType.EXIT_LOCK");
  }
}
