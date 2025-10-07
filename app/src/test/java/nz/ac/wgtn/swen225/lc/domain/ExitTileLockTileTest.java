package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ExitTileLockTileTest {
  @Test
  public void testExitTileLockTile() {
    // Create an ExitTileLockTile object
    ExitLockTile exitLockTile = new ExitLockTile();

    // Verify that the ExitTileLockTile is an instance of Tile
    assertInstanceOf(Tile.class, exitLockTile);
  }
}
