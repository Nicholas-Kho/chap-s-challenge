package nz.ac.wgtn.swen225.lc.renderer;

import java.util.*;
import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * This class is for rendering test purposes only.
 *
 * @author Laurie Rolfe
 */
public class DummyMaze {

  public static List<List<Tile>> makeMaze() {
    List<List<Tile>> grid = new ArrayList<>();

    for (int r = 0; r < 20; r++) {
      List<Tile> row = new ArrayList<>();
      for (int c = 0; c < 20; c++) {
        if (r == 0 || r == 19 || c == 0 || c == 19) {
          row.add(new WallTile());
        } else {
          row.add(new EmptyTile());
        }
      }
      grid.add(row);
    }

    grid.get(2).set(2, new TreasureTile());
    grid.get(5).set(10, new TreasureTile());
    grid.get(14).set(7, new TreasureTile());

    grid.get(18).set(18, new ExitTile());

    grid.get(3).set(15, new InfoTile("Test Info"));

    grid.get(1).set(10, new ExitLockTile());

    grid.get(6).set(4, new KeyTile(KeyColor.RED));
    grid.get(6).set(12, new KeyTile(KeyColor.BLUE));
    grid.get(10).set(3, new KeyTile(KeyColor.GREEN));
    grid.get(15).set(15, new KeyTile(KeyColor.YELLOW));

    grid.get(3).set(7, new LockedDoorTile(KeyColor.RED));
    grid.get(7).set(18, new LockedDoorTile(KeyColor.BLUE));
    grid.get(12).set(10, new LockedDoorTile(KeyColor.GREEN));
    grid.get(16).set(5, new LockedDoorTile(KeyColor.YELLOW));

    return grid;
  }
}
