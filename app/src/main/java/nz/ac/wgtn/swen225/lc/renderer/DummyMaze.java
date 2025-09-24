package nz.ac.wgtn.swen225.lc.renderer;

import java.util.*;
import nz.ac.wgtn.swen225.lc.domain.*;

public class DummyMaze {

  /**
   * This class is for rendering test purposes only.
   *
   * @author Laurie Rolfe
   */
  public static List<List<Tile>> makeMaze() {
    List<List<Tile>> grid = new ArrayList<>();

    for (int r = 0; r < 20; r++) {
      List<Tile> row = new ArrayList<>();
      for (int c = 0; c < 20; c++) {
        if (r == 0 || r == 20 - 1 || c == 0 || c == 20 - 1) {
          row.add(new WallTile());
        } else if (r == 10 && c == 10) {
          row.add(new ExitLockTile());
        } else if (r == 1 && c == 20 - 2) {
          row.add(new ExitTile());
        } else if (r == 7 && c == 20 - 2) {
          row.add(new LockedDoorTile(KeyColor.GREEN));
        } else if (r == 4 && c == 20 - 2) {
          row.add(new KeyTile(KeyColor.GREEN));
        } else {
          row.add(new EmptyTile());
        }
      }
      grid.add(row);
    }
    return grid;
  }
}
