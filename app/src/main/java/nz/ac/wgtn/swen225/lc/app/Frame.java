package nz.ac.wgtn.swen225.lc.app;

import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

class Frame extends JFrame {
  private static final int GAME_PANEL_WIDTH = 1920 / 2;
  private static final int GAME_PANEL_HEIGHT = 1080 / 2;

  Frame() {
    if (!SwingUtilities.isEventDispatchThread()) {
      SwingUtilities.invokeLater(Frame::new);
      return;
    }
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
}
