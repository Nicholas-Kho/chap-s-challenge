package nz.ac.wgtn.swen225.lc.renderer;

import java.util.List;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import nz.ac.wgtn.swen225.lc.domain.*;

public class RendererDemo {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          List<List<Tile>> grid =
              List.of(
                  List.of(new EmptyTile(), new ExitLockTile(), new EmptyTile()),
                  List.of(new EmptyTile(), new EmptyTile(), new ExitLockTile()),
                  List.of(new ExitLockTile(), new EmptyTile(), new EmptyTile()));

          JFrame frame = new JFrame("Renderer Demo");
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.add(new RendererPanel(grid));
          frame.setSize(400, 400);
          frame.setLocationRelativeTo(null);
          frame.setVisible(true);
        });
  }
}
