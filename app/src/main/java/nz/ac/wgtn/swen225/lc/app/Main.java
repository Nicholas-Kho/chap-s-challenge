package nz.ac.wgtn.swen225.lc.app;

import javax.swing.SwingUtilities;

/**
 * The {@code Main} class serves as the entry point of the application.
 *
 * <p>It launches the graphical user interface for the game by initializing an {@link AppFrame}
 * instance on the Swing Event Dispatch Thread (EDT), ensuring thread-safe creation and management
 * of Swing components.
 *
 * <p>Usage:
 *
 * <pre>
 *   java nz.ac.wgtn.swen225.lc.app.Main
 * </pre>
 *
 * @see AppFrame
 * @see SwingUtilities
 * @author Piper Inns Hall
 */
public class Main {

  /**
   * The main method that starts the application.
   *
   * <p>Invokes the {@link AppFrame} constructor asynchronously using {@link
   * SwingUtilities#invokeLater(Runnable)} to comply with Swing’s single-threaded GUI model.
   *
   * @param args command-line arguments (not used)
   * @see AppFrame
   * @see SwingUtilities#invokeLater(Runnable)
   * @author Piper Inns Hall
   */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(AppFrame::new);
  }
}
