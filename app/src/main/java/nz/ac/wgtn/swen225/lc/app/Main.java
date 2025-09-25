package nz.ac.wgtn.swen225.lc.app;

import javax.swing.SwingUtilities;
import nz.ac.wgtn.swen225.lc.recorder.Recorder;

public class Main {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(AppFrame::new);
    Recorder r = new Recorder();
    r.storeMockMaze();
  }
}
