package nz.ac.wgtn.swen225.lc.app;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Manages the different states of the application, providing lambdas for the main menu and game
 * states, along with setup and cleanup logic.
 */
public class AppPanel extends JPanel {

  /** Preferred width of JPanel */
  private static final int WIDTH = 512;

  /** Preferred height of JPanel */
  private static final int HEIGHT = 350;

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** Ref used to hold the gameOverState for forward references */
  private Ref gameOverRef = new Ref();

  /** Mutable holder for an AppState, used for forward references. */
  private static class Ref {
    /** The AppState held by this reference. */
    public AppState state;
  }

  /** Constructs the state manager for the given frame. */
  public AppPanel() {
    assert SwingUtilities.isEventDispatchThread();
    setPreferredSize(new Dimension(WIDTH, HEIGHT));
    setLayout(new BorderLayout());
    changeState(menuState);
    gameOverRef.state = gameOverState;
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
        final int time = 5;
        final JLabel label = new JLabel(Icons.Background.icon);
        final AppController controller = new AppController(List.of());
        JTextPane timeText = new JTextPane();
        timeText.setText("Time: " + time + "s");
        timeText.setForeground(Color.RED);
        timeText.setOpaque(false);
        timeText.setBounds(20, 20, 150, 30);
        Timer t =
            new AppTimer(
                time,
                e -> timeText.setText("Time: " + ((AppTimer) e.getSource()).remaining() + "s"),
                () -> changeState(gameOverRef.state));
        return state(
            () -> {
              add(label, BorderLayout.CENTER);
              add(timeText, BorderLayout.NORTH);
              addKeyListener(controller);
              t.start();
            },
            () -> {
              remove(label);
              remove(timeText);
              removeKeyListener(controller);
              t.stop();
            });
      };

  /**
   * The game over state of the application.
   *
   * <p>Triggered when the player loses (e.g., time runs out or an enemy catches them). Displays a
   * game-over message and resets to the menu.
   *
   * <p>TODO
   */
  public final AppState gameOverState =
      () -> {
        JLabel gameOverLabel = new JLabel("GAME OVER");
        return state(
            () -> {
              add(gameOverLabel, BorderLayout.CENTER);
            },
            () -> {
              remove(gameOverLabel);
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
