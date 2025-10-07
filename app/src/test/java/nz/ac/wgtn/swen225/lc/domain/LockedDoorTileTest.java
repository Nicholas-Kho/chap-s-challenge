package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class LockedDoorTileTest {
  @Test
  public void testLockedDoorTileIsWalkable() {
    LockedDoorTile lockedDoorTile = new LockedDoorTile(true, Keys.RED);
    assertFalse(lockedDoorTile.isWalkable());

    // reassign the new unlocked version
    lockedDoorTile = lockedDoorTile.switchState();

    assertTrue(lockedDoorTile.isWalkable());
  }
}
