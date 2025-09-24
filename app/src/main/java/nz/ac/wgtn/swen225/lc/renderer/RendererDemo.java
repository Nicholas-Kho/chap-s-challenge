package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.Point;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * This class is for rendering test purposes only.
 *
 * @author Laurie Rolfe
 */
public class RendererDemo {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          var grid = DummyMaze.makeMaze();
          Chap chap = new Chap(new Point(5, 5));
          Maze maze = new Maze(grid);

          RendererPanel panel = new RendererPanel(grid, chap);

          JFrame frame = new JFrame("Renderer Demo");
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.add(panel);
          frame.setSize(800, 800);
          frame.setResizable(false);
          frame.setLocationRelativeTo(null);
          frame.setVisible(true);
        });
  }
}
