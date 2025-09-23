package nz.ac.wgtn.swen225.lc.renderer;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import nz.ac.wgtn.swen225.lc.domain.*;

/** Simple test harness that creates a dummy maze and shows it in a JFrame. */
public class TileGridTestFrame {

  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          JFrame frame = new JFrame("Renderer Tile Grid Test");

          // build a 5x5 dummy grid with one of each tile type
          List<List<Tile>> grid = new ArrayList<>();
          grid.add(
              List.of(
                  new WallTile(),
                  new EmptyTile(),
                  new TreasureTile(),
                  new ExitTile(),
                  new InfoTile()));
          grid.add(
              List.of(
                  new KeyTile(KeyColor.RED),
                  new KeyTile(KeyColor.BLUE),
                  new KeyTile(KeyColor.GREEN),
                  new KeyTile(KeyColor.YELLOW),
                  new InfoTile()));
          grid.add(
              List.of(
                  new ExitLockTile(),
                  new EmptyTile(),
                  new WallTile(),
                  new TreasureTile(),
                  new EmptyTile()));
          grid.add(
              List.of(
                  new LockedDoorTile(KeyColor.RED),
                  new LockedDoorTile(KeyColor.BLUE),
                  new LockedDoorTile(KeyColor.GREEN),
                  new LockedDoorTile(KeyColor.YELLOW),
                  new EmptyTile()));
          grid.add(
              List.of(
                  new WallTile(),
                  new EmptyTile(),
                  new TreasureTile(),
                  new ExitTile(),
                  new InfoTile()));

          RendererPanel panel = new RendererPanel(grid);
          frame.add(panel);

          frame.setSize(400, 400);
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.setVisible(true);
        });
  }
}
