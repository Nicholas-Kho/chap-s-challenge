package nz.ac.wgtn.swen225.lc.app;

import javax.swing.SwingUtilities;

public class Main {
  public void start() {
    SwingUtilities.invokeLater(Frame::new);
  }

  public static void main(String[] args) {
    new Main().start();
  }
}
