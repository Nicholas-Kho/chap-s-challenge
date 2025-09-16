package nz.ac.wgtn.swen225.lc.app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * The main application window for the Chips Challenge application.
 *
 * <p>This frame manages the overall GUI and delegates state management to {@link AppStates}.
 *
 * @author Piper Inns Hall
 */
public class AppFrame extends JFrame {

  /**
   * Creates and displays the main application frame.
   *
   * <p>Initializes window properties (title, size, close operation), centers the window on screen,
   * and makes it visible. Also creates an {@link AppPanel} instance, which starts the application
   * in the menu state.
   *
   * <p><b>Note:</b> This constructor must be called on the Swing Event Dispatch Thread.
   */
  public AppFrame() {
    assert SwingUtilities.isEventDispatchThread();
    setTitle("Larry Crofts Adventures");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setUndecorated(true);
    setResizable(false);
    setContentPane(new AppPanel());
    pack();
    setLocationRelativeTo(null);
    setVisible(true);
  }
}
