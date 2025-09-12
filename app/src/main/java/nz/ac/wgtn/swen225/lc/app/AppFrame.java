package nz.ac.wgtn.swen225.lc.app;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

class AppFrame extends JFrame {
  private static final int GAME_PANEL_WIDTH = 512;
  private static final int GAME_PANEL_HEIGHT = 350;

  private State state = () -> {};
  private Runnable cleanup = () -> {};

  @FunctionalInterface
  private interface State {
    void enter();
  }

  AppFrame() {
    assert SwingUtilities.isEventDispatchThread();
    setTitle("Chips Challenge");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setPreferredSize(new Dimension(GAME_PANEL_WIDTH, GAME_PANEL_HEIGHT));

    JLabel backgroundLabel = new JLabel(ImgIcons.Background.icon);
    add(backgroundLabel);

    pack();
    setLocationRelativeTo(null);
    setResizable(false);
    setVisible(true);
  }

  State menuState =
      () -> {
        cleanup = () -> {};
      };

  void changeState(State s) {
    cleanup.run(); // Clean up the previous state
    (state = s).enter();
  }
}
