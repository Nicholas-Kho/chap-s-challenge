package nz.ac.wgtn.swen225.lc.renderer;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class TileDemo {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          JFrame frame = new JFrame("Tile Renderer Demo");
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.add(new TileFrame());
          frame.pack();
          frame.setLocationRelativeTo(null);
          frame.setVisible(true);
        });
  }
}
