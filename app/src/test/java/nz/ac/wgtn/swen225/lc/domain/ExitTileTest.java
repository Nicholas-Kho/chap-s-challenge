package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class ExitTileTest {
  @Test
  public void testExitTileIsWalkable() {
    ExitTile exitTile = new ExitTile();
    // Verify that the ExitTile is walkable
    assertTrue(exitTile.isWalkable());
  }
}
