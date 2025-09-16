package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.util.function.Supplier;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Manages the different states of the application, providing lambdas for the states, along with
 * setup and cleanup logic.
 *
 * @author Piper Inns Hall
 */
public class AppPanel extends JPanel {

  /** The screen size of the display. */
  private static final Dimension SIZE = Toolkit.getDefaultToolkit().getScreenSize();

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** Supplier used to hold the gameState for forward references */
  private Supplier<AppState> gameSupplier;

  /** Supplier used to hold the gameOverState for forward references */
  private Supplier<AppState> gameOverSupplier;

  /** Constructs the state manager for the given frame. */
  public AppPanel() {
    assert SwingUtilities.isEventDispatchThread();
    setPreferredSize(SIZE);
    setLayout(null);
    changeState(menuState);
    gameSupplier = () -> gameState;
    gameOverSupplier = () -> gameOverState;
  }

  // =======================================STATE MANAGEMENT=======================================

  /**
   * Cleans up the previous state and changes to a new state.
   *
   * @param s the state to change to
   */
  public void changeState(final AppState s) {
    assert SwingUtilities.isEventDispatchThread();
    assert s != null : "AppState cannot be null";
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
    assert start != null : "Start runnable cannot be null";
    assert stop != null : "Stop runnable cannot be null";
    start.run(); // Run state setup logic immediately
    revalidate();
    repaint();
    return stop; // Store cleanup logic
  }

  // =============================================HELPER===========================================

  /**
   * Scales a size value by a given factor and rounds it down to the nearest integer.
   *
   * <p>Useful for calculating positions, dimensions, or padding relative to a reference size, such
   * as screen width or height.
   *
   * @param size the base size (e.g., screen width or height)
   * @param factor the scaling factor (e.g., 0.04 for 4% of the base size)
   * @return the scaled size as an integer
   */
  private static int scale(final int size, final double factor) {
    return (int) (size * factor);
  }

  // =============================================STATE============================================

  /**
   * The game state of the application, running the main game loop.
   *
   * <p>TODO
   */
  public final AppState gameState =
      () -> {
        final int w = SIZE.width;
        final int h = SIZE.height;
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
        final int w = SIZE.width;
        final int h = SIZE.height;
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

  /**
   * The main menu state of the application.
   *
   * <p>Displays a background icon and sets up a key listener for menu controls.
   */
  public final AppState menuState =
      () -> {
        final int w = SIZE.width;
        final int h = SIZE.height;

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.MAIN_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // ------------------------------------------TITLE------------------------------------------

        final String titleText = "Some Kinda Game";
        final int titlePadX = scale(w, 0.04);
        final int titlePadY = scale(h, 0.04);
        final float titleFontSize = scale(h, 0.13);
        final Font titleFont = Fonts.FONDAMENTO_REGULAR.sized(titleFontSize);
        final JComponent title =
            ((AppComponent)
                    g -> {
                      g.setFont(titleFont);
                      g.setColor(Color.BLACK);
                      g.drawString(titleText, 0, g.getFontMetrics().getAscent());
                    })
                .toComponent(
                    c ->
                        new Dimension(
                            c.getFontMetrics(titleFont).stringWidth(titleText),
                            c.getFontMetrics(titleFont).getHeight()));
        final Dimension titleSize = title.getPreferredSize();
        title.setSize(titleSize);
        title.setLocation(w - titleSize.width - titlePadX, titlePadY);

        // ------------------------------------------BUTTONS----------------------------------------

        final int buttonPadX = scale(w, 0.08);
        final int buttonPadY = scale(h, 0.08);
        final int buttonWidth = scale(w, 0.25);
        final int buttonStartX = w - buttonWidth - buttonPadX;
        final int buttonStartY = buttonPadY + titleSize.height;

        final AppButton startButton =
            new AppButton(
                Icons.START_IDLE,
                Icons.START_HOVER,
                buttonWidth,
                buttonStartX,
                buttonStartY,
                () -> changeState(gameState));

        final AppButton loadButton =
            new AppButton(
                Icons.LOAD_IDLE,
                Icons.LOAD_HOVER,
                buttonWidth,
                buttonStartX,
                startButton.getY() + startButton.getHeight(),
                () -> {});

        final AppButton optionsButton =
            new AppButton(
                Icons.OPTIONS_IDLE,
                Icons.OPTIONS_HOVER,
                buttonWidth,
                buttonStartX,
                loadButton.getY() + loadButton.getHeight(),
                () -> {});

        final AppButton extrasButton =
            new AppButton(
                Icons.EXTRAS_IDLE,
                Icons.EXTRAS_HOVER,
                buttonWidth,
                buttonStartX,
                optionsButton.getY() + optionsButton.getHeight(),
                () -> {});

        final AppButton aboutButton =
            new AppButton(
                Icons.ABOUT_IDLE,
                Icons.ABOUT_HOVER,
                buttonWidth,
                buttonStartX,
                extrasButton.getY() + extrasButton.getHeight(),
                () -> {});

        final AppButton helpButton =
            new AppButton(
                Icons.HELP_IDLE,
                Icons.HELP_HOVER,
                buttonWidth,
                buttonStartX,
                aboutButton.getY() + aboutButton.getHeight(),
                () -> {});

        final AppButton quitButton =
            new AppButton(
                Icons.QUIT_IDLE,
                Icons.QUIT_HOVER,
                buttonWidth,
                buttonStartX,
                helpButton.getY() + helpButton.getHeight(),
                () -> SwingUtilities.getWindowAncestor(this).dispose());

        // ------------------------------------------ENTER------------------------------------------

        return state(
            () -> {
              add(title);
              add(startButton);
              add(loadButton);
              add(optionsButton);
              add(extrasButton);
              add(aboutButton);
              add(helpButton);
              add(quitButton);
              add(bg);
            },
            () -> {
              remove(title);
              remove(startButton);
              remove(loadButton);
              remove(optionsButton);
              remove(extrasButton);
              remove(aboutButton);
              remove(helpButton);
              remove(quitButton);
              remove(bg);
            });
      };
}
