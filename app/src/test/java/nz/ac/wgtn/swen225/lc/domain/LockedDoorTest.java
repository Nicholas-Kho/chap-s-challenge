package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class LockedDoorTest {
  @Test
  void testIsWalkable() {
    LockedDoor door = new LockedDoor(KeyColor.RED);
    assertFalse(door.isWalkable(), "LockedDoor should not be walkable");
  }

  @Test
  void testGetTileType() {
    LockedDoor door = new LockedDoor(KeyColor.BLUE);
    assertEquals(
        TileType.LOCKED_DOOR, door.getTileType(), "LockedDoor should return TileType.LOCKED_DOOR");
  }

  @Test
  void testGetColor() {
    LockedDoor door = new LockedDoor(KeyColor.GREEN);
    assertEquals(KeyColor.GREEN, door.getColor(), "LockedDoor should return the correct color");
  }
}
