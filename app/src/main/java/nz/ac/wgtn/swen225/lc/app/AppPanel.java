package nz.ac.wgtn.swen225.lc.app;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Manages the different states of the application, providing lambdas for the main menu and game
 * states, along with setup and cleanup logic.
 */
public class AppPanel extends JPanel {
  private static final int WIDTH = 512;
  private static final int HEIGHT = 350;

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** Constructs the state manager for the given frame. */
  public AppPanel() {
    assert SwingUtilities.isEventDispatchThread();
    setPreferredSize(new Dimension(WIDTH, HEIGHT));
    setLayout(new BorderLayout());
    changeState(menuState);
  }

  /**
   * Cleans up the previous state and changes to a new state.
   *
   * @param s the state to change to
   */
  public void changeState(final AppState s) {
    assert SwingUtilities.isEventDispatchThread();
    cleanup.run(); // Cleanup previous state
    cleanup = s.enter(); // Setup new state
  }

  /**
   * Runs arbitrary setup code and returns a cleanup Runnable.
   *
   * <p>This method runs the {@code start} Runnable immediately, then stores {@code stop} as the
   * cleanup logic for later.
   *
   * @param start code to run immediately when entering the state
   * @param stop code to run when cleaning up the state
   * @return a Runnable representing the cleanup logic
   */
  private Runnable enterState(final Runnable start, final Runnable stop) {
    start.run(); // Run state setup logic immediately
    revalidate();
    repaint();
    return stop; // Store cleanup logic
  }

  /**
   * The main menu state of the application.
   *
   * <p>Displays a background icon and sets up a key listener for menu controls.
   */
  public final AppState menuState =
      () -> {
        final JLabel label = new JLabel(Icons.Background.icon);
        final AppController controller = new AppController(List.of());
        return enterState(
            () -> {
              add(label);
              addKeyListener(controller);
            },
            () -> {
              remove(label);
              removeKeyListener(controller);
            });
      };

  /**
   * The game state of the application, running the main game loop.
   *
   * <p>Displays a label indicating the game is running and starts a timer for game ticks.
   */
  public final AppState gameState =
      () -> {
        final JLabel label = new JLabel("Game running...");
        final Timer timer =
            new Timer(
                34, // Delay between ticks
                _ -> {
                  /* game loop */
                });
        return enterState(
            () -> {
              add(label);
              timer.start();
            },
            () -> {
              remove(label);
              timer.stop();
            });
      };
}
