package nz.ac.wgtn.swen225.lc.app;

import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

class Frame extends JFrame {
  private static final int GAME_PANEL_WIDTH = 1920 / 2;
  private static final int GAME_PANEL_HEIGHT = 1080 / 2;

  Frame() {
    if (SwingUtilities.isEventDispatchThread()) {
    } else {
      SwingUtilities.invokeLater(() -> {});
    }
    setTitle("Chips Challenge");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    getContentPane().setPreferredSize(new Dimension(GAME_PANEL_WIDTH, GAME_PANEL_HEIGHT));


    pack();
    setLocationRelativeTo(null);
    setResizable(false);
    setVisible(true);
  }
}
