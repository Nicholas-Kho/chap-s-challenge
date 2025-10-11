package nz.ac.wgtn.swen225.lc.app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * The main application window for the Chips Challenge application.
 *
 * <p>This frame manages the overall GUI, including the main content panel, and delegates state
 * management to {@link AppStates}. It serves as the top-level container for the application.
 *
 * @see JFrame
 * @see AppPanel
 * @see AppStates
 * @author Piper Inns Hall
 */
public class AppFrame extends JFrame {

  /**
   * Constructs and displays the main application frame.
   *
   * <p>This constructor sets window properties (title, size, close operation), centers the window
   * on screen, and makes it visible. It also initializes an {@link AppPanel}, which starts the
   * application in the menu state.
   *
   * <p><b>Note:</b> This constructor must be called on the Swing Event Dispatch Thread (EDT) to
   * ensure thread-safe GUI initialization.
   *
   * @see SwingUtilities#isEventDispatchThread()
   * @see AppPanel
   * @see AppStates
   * @author Piper Inns Hall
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
