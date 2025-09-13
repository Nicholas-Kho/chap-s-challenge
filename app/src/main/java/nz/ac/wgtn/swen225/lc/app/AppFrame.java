package nz.ac.wgtn.swen225.lc.app;

import java.awt.Dimension;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

class AppFrame extends JFrame {
  private static final int GAME_PANEL_WIDTH = 512;
  private static final int GAME_PANEL_HEIGHT = 350;

  private Runnable cleanup = () -> {};

  @FunctionalInterface
  private interface State {
    Runnable enter(); // Return cleanup
  }

  AppFrame() {
    assert SwingUtilities.isEventDispatchThread();
    setTitle("Chips Challenge");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setPreferredSize(new Dimension(GAME_PANEL_WIDTH, GAME_PANEL_HEIGHT));
    setResizable(false);
    setVisible(true);
    pack();
    setLocationRelativeTo(null); // Center of the screen

    changeState(menuState);
  }

  State menuState =
      () -> {
        JLabel background = new JLabel(Icons.Background.icon);
        add(background);
        revalidate();
        repaint();

        AppController controller = new AppController(List.of());
        addKeyListener(controller);

        return () -> {
          remove(background);
          revalidate();
          repaint();
        };
      };

  State gameState =
      () -> {
        JLabel gameLabel = new JLabel("Game running...");
        add(gameLabel);
        revalidate();
        repaint();

        Timer timer = new Timer(34, _ -> {});
        timer.start();

        return () -> {
          timer.stop();
          remove(gameLabel);
          revalidate();
          repaint();
        };
      };

  void changeState(State s) {
    cleanup.run();
    cleanup = s.enter();
  }
}
