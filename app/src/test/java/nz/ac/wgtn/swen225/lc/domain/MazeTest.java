package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.*;
import java.util.List;
import org.junit.jupiter.api.Test;

public class MazeTest {
  @Test
  void testGetTile() {
    List<List<Tile>> layout =
        List.of(
            List.of(new EmptyTile(), new WallTile()),
            List.of(new InfoTile("Info"), new EmptyTile()));

    Maze maze = new Maze(layout);
    assertEquals(TileType.EMPTY, maze.getTile(new Point(0, 0)).getTileType());
    assertEquals(TileType.WALL, maze.getTile(new Point(1, 0)).getTileType());
    assertEquals(TileType.INFO, maze.getTile(new Point(0, 1)).getTileType());
    assertEquals(TileType.EMPTY, maze.getTile(new Point(1, 1)).getTileType());
  }

  @Test
  void testIsWithinBounds() {
    List<List<Tile>> layout =
        List.of(
            List.of(new EmptyTile(), new WallTile()),
            List.of(new InfoTile("Info"), new EmptyTile()));
    Maze maze = new Maze(layout);

    assertTrue(maze.isWithinBounds(new Point(0, 0)));
    assertTrue(maze.isWithinBounds(new Point(1, 1)));
    assertFalse(maze.isWithinBounds(new Point(-1, 0)));
    assertFalse(maze.isWithinBounds(new Point(0, -1)));
    assertFalse(maze.isWithinBounds(new Point(2, 0)));
    assertFalse(maze.isWithinBounds(new Point(0, 2)));
  }
}
