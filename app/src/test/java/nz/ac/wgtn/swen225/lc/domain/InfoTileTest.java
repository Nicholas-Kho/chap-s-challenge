package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class InfoTileTest {
  @Test
  public void testInfoTileIsWalkable() {
    InfoTile infoTile = new InfoTile("Test Info");
    // Verify that the InfoTile is walkable
    assertTrue(infoTile.isWalkable());
  }
}
