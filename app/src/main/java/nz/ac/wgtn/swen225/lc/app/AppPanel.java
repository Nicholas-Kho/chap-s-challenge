package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Toolkit;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Manages the different states of the application, providing lambdas for the states, along with
 * setup and cleanup logic.
 */
public class AppPanel extends JPanel {

  /** The screen size of the display. */
  private static final Dimension SIZE = Toolkit.getDefaultToolkit().getScreenSize();

  /** The screen width in pixels. */
  private static final int WIDTH = SIZE.width;

  /** The screen height in pixels. */
  private static final int HEIGHT = SIZE.height;

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** Ref used to hold the gameState for forward references */
  private final Ref gameRef = new Ref();

  /** Ref used to hold the gameOverState for forward references */
  private final Ref gameOverRef = new Ref();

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
    gameRef.state = gameState;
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
        final int w = Toolkit.getDefaultToolkit().getScreenSize().width;
        final int h = Toolkit.getDefaultToolkit().getScreenSize().height;

        final JLabel bg = new JLabel(Icons.MAIN_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final String titleText = "Some Kinda Game";
        final float titleFontSize = h * 0.1f;
        final Font titleFont = Fonts.FONDAMENTO_REGULAR.sized(titleFontSize);
        final JComponent titleComponent =
            ((AppComponent)
                    g -> {
                      g.setFont(titleFont);
                      g.setColor(Color.BLACK);
                      final FontMetrics fm = g.getFontMetrics();
                      g.drawString(titleText, 0, fm.getAscent());
                    })
                .toComponent(
                    c -> {
                      final FontMetrics fm = c.getFontMetrics(titleFont);
                      return new Dimension(fm.stringWidth(titleText), fm.getHeight());
                    });
        final Dimension titleSize = titleComponent.getPreferredSize();
        final int titleXPad = (int) (w * 0.04);
        final int titleYPad = (int) (h * 0.04);
        final int titleX = w - titleSize.width - titleXPad;
        final int titleY = titleYPad;
        titleComponent.setBounds(titleX, titleY, titleSize.width, titleSize.height);

        final int startIconW = Icons.START_IDLE.icon.getIconWidth();
        final int startIconH = Icons.START_IDLE.icon.getIconHeight();
        final int startButtonW = (int) (w * 0.3);
        final int startButtonH = (int) ((double) startButtonW / startIconW * startIconH);
        final AppButton startButton =
            new AppButton(
                Icons.START_IDLE.scaled(startButtonW, startButtonH),
                Icons.START_HOVER.scaled(startButtonW, startButtonH),
                () -> changeState(gameRef.state));
        final int startButtonX = w - startButtonW - titleXPad;
        final int startButtonY = titleY + titleSize.height + (int) (h * 0.05);
        startButton.setPosition(startButtonX, startButtonY);

        final int loadIconW = Icons.LOAD_IDLE.icon.getIconWidth();
        final int loadIconH = Icons.LOAD_IDLE.icon.getIconHeight();
        final int loadButtonW = (int) (w * 0.3);
        final int loadButtonH = (int) ((double) loadButtonW / loadIconW * loadIconH);
        final AppButton loadButton =
            new AppButton(
                Icons.LOAD_IDLE.scaled(loadButtonW, loadButtonH),
                Icons.LOAD_HOVER.scaled(loadButtonW, loadButtonH),
                () -> changeState(gameRef.state));
        final int loadButtonX = startButtonX;
        final int loadButtonY = startButtonY + startButtonH;
        loadButton.setPosition(loadButtonX, loadButtonY);

        final int optionsIconW = Icons.OPTIONS_IDLE.icon.getIconWidth();
        final int optionsIconH = Icons.OPTIONS_IDLE.icon.getIconHeight();
        final int optionsButtonW = (int) (w * 0.3);
        final int optionsButtonH = (int) ((double) optionsButtonW / optionsIconW * optionsIconH);
        final AppButton optionsButton =
            new AppButton(
                Icons.OPTIONS_IDLE.scaled(optionsButtonW, optionsButtonH),
                Icons.OPTIONS_HOVER.scaled(optionsButtonW, optionsButtonH),
                () -> changeState(gameRef.state));
        final int optionsButtonX = loadButtonX;
        final int optionsButtonY = loadButtonY + loadButtonH;
        optionsButton.setPosition(optionsButtonX, optionsButtonY);

        return state(
            () -> {
              add(titleComponent);
              add(startButton);
              add(loadButton);
              add(optionsButton);
              add(bg);
            },
            () -> {
              remove(titleComponent);
              remove(startButton);
              remove(loadButton);
              remove(optionsButton);
              remove(bg);
            });
      };

  /**
   * The game state of the application, running the main game loop.
   *
   * <p>TODO
   */
  public final AppState gameState =
      () -> {
        final int w = Toolkit.getDefaultToolkit().getScreenSize().width;
        final int h = Toolkit.getDefaultToolkit().getScreenSize().height;
        final JLabel gameLabel = new JLabel("Game Playing");
        gameLabel.setBounds(0, 0, w, h);
        return state(
            () -> {
              add(gameLabel);
            },
            () -> {
              remove(gameLabel);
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
        final int w = Toolkit.getDefaultToolkit().getScreenSize().width;
        final int h = Toolkit.getDefaultToolkit().getScreenSize().height;
        final JLabel gameOverLabel = new JLabel("GAME OVER");
        gameOverLabel.setBounds(0, 0, w, h);
        return state(
            () -> {
              add(gameOverLabel);
            },
            () -> {
              remove(gameOverLabel);
            });
      };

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
  public final AppState loadState = () -> state(() -> {}, () -> {});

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
   * The pause state of the application.
   *
   * <p>Triggered when the player presses SPACE. Freezes the game and displays a pause message or
   * dialog.
   *
   * <p>TODO
   */
  public final AppState pauseState = () -> state(() -> {}, () -> {});
}
