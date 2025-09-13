package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class LockedDoorTileTest {
  @Test
  void testIsWalkable() {
    LockedDoorTile door = new LockedDoorTile(KeyColor.RED);
    assertFalse(door.isWalkable(), "LockedDoor should not be walkable");
  }

  @Test
  void testGetTileType() {
    LockedDoorTile door = new LockedDoorTile(KeyColor.BLUE);
    assertEquals(
        TileType.LOCKED_DOOR, door.getTileType(), "LockedDoor should return TileType.LOCKED_DOOR");
  }

  @Test
  void testGetColor() {
    LockedDoorTile door = new LockedDoorTile(KeyColor.GREEN);
    assertEquals(KeyColor.GREEN, door.getColor(), "LockedDoor should return the correct color");
  }
}
