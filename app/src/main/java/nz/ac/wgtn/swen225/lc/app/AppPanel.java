package nz.ac.wgtn.swen225.lc.app;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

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
  private Runnable state(final Runnable start, final Runnable stop) {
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
        return state(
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
   * <p>TODO
   */
  public final AppState gameState = () -> state(() -> {}, () -> {});

  /**
   * The pause state of the application.
   *
   * <p>Triggered when the player presses SPACE. Freezes the game and displays a pause message or
   * dialog.
   *
   * <p>TODO
   */
  public final AppState pauseState = () -> state(() -> {}, () -> {});

  /**
   * The victory state of the application.
   *
   * <p>Triggered when the player completes a level. Displays a victory message and transitions to
   * the next level or menu.
   *
   * <p>TODO
   */
  public final AppState victoryState = () -> state(() -> {}, () -> {});

  /**
   * The game over state of the application.
   *
   * <p>Triggered when the player loses (e.g., time runs out or an enemy catches them). Displays a
   * game-over message and resets to the menu.
   *
   * <p>TODO
   */
  public final AppState gameOverState = () -> state(() -> {}, () -> {});

  /**
   * The help state of the application.
   *
   * <p>Displays game instructions and controls.
   *
   * <p>TODO
   */
  public final AppState helpState = () -> state(() -> {}, () -> {});

  /**
   * The replay state of the application.
   *
   * <p>Replays a recorded game session, controlled by the Recorder module.
   *
   * <p>TODO
   */
  public final AppState replayState = () -> state(() -> {}, () -> {});
}
