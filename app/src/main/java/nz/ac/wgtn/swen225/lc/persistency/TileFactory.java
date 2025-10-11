package nz.ac.wgtn.swen225.lc.persistency;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import nz.ac.wgtn.swen225.lc.domain.*;

/** Factory for creating concrete Tile objects from JSON strings */
public class TileFactory {
  private static final Map<String, Supplier<Tile>> tileMap = new HashMap<>();

  static {
    tileMap.put("W", WallTile::new);
    tileMap.put("#", EmptyTile::new);
    tileMap.put("T", TreasureTile::new);
    tileMap.put("X", ExitTile::new);
    tileMap.put("L", ExitLockTile::new);
    tileMap.put(
        "I", () -> new InfoTile("To complete the level, collect all the pumpkins. Good luck!"));
    tileMap.put("~", LavaTile::new);

    tileMap.put("A", () -> new TeleportTile(1));
    tileMap.put("C", () -> new TeleportTile(2));

    // Keys
    tileMap.put("1", () -> new KeyTile(Keys.RED));
    tileMap.put("2", () -> new KeyTile(Keys.GREEN));
    tileMap.put("3", () -> new KeyTile(Keys.BLUE));
    tileMap.put("4", () -> new KeyTile(Keys.YELLOW));

    // Locked doors
    tileMap.put("R", () -> new LockedDoorTile(Keys.RED));
    tileMap.put("G", () -> new LockedDoorTile(Keys.GREEN));
    tileMap.put("B", () -> new LockedDoorTile(Keys.BLUE));
    tileMap.put("Y", () -> new LockedDoorTile(Keys.YELLOW));
  }

  /**
   * This method creates a tile from it's string name.
   *
   * @param tileName the string(from JSON)
   * @return a new Tile object
   */
  public static Tile createTile(String tileName) {
    Supplier<Tile> supplier =
        tileMap.get(tileName.toUpperCase()); // ensures all tilenames are uppercase
    if (supplier == null) {
      throw new IllegalArgumentException("Unknown tile type: " + tileName);
    }
    return supplier.get();
  }
}
