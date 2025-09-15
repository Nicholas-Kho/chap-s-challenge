package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Manages the different states of the application, providing lambdas for the main menu and game
 * states, along with setup and cleanup logic.
 */
public class AppPanel extends JPanel {

  /** Preferred width of JPanel */
  private static final int WIDTH = 1920;

  /** Preferred height of JPanel */
  private static final int HEIGHT = 1080;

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
    setLayout(null);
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
        final JLabel bg = new JLabel(Icons.MAIN_MENU_BACKGROUND.icon);
        bg.setBounds(0, 0, WIDTH, HEIGHT);

        String titleText = "Untitled Game";
        Font titleFont = Fonts.FONDAMENTO_REGULAR.sized(144f);
        final JComponent title =
            new JComponent() {
              @Override
              protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setFont(titleFont);
                g.setColor(Color.RED);
                FontMetrics fm = g.getFontMetrics();
                g.drawString(titleText, 0, fm.getAscent());
              }

              @Override
              public Dimension getPreferredSize() {
                FontMetrics fm = getFontMetrics(titleFont);
                return new Dimension(fm.stringWidth(titleText), fm.getHeight());
              }
            };
        Dimension size = title.getPreferredSize();
        title.setBounds(WIDTH - size.width, 50, size.width, size.height);

        return state(
            () -> {
              add(title);
              add(bg);
            },
            () -> {
              remove(title);
              remove(bg);
            });
      };

  /**
   * The game state of the application, running the main game loop.
   *
   * <p>TODO
   */
  public final AppState gameState = () -> state(() -> {}, () -> {});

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
              add(gameOverLabel);
            },
            () -> {
              remove(gameOverLabel);
            });
      };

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
