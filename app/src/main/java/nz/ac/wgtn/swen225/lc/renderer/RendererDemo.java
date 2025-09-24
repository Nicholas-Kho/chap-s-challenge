package nz.ac.wgtn.swen225.lc.renderer;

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
          JFrame frame = new JFrame("Renderer Demo");
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.add(new RendererPanel(DummyMaze.makeMaze()));
          frame.setSize(800, 800);
          frame.setResizable(false);
          frame.setLocationRelativeTo(null);
          frame.setVisible(true);
        });
  }
}
