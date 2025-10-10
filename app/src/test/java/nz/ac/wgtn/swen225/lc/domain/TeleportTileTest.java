package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class TeleportTileTest {
  @Test
  public void testTeleportTileIsWalkable() {
    TeleportTile tp = new TeleportTile(1);
    // Verify that the ExitTile is walkable
    assertTrue(tp.isWalkable());
  }
}
