package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.font.FontRenderContext;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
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

  /** The scaling factor of a titles padding. */
  private static final double TITLE_PAD_SCALE = 0.04;

  /** The scaling factor of a titles font. */
  private static final double TITLE_FONT_SCALE = 0.13;

  /** The scaling factor of a buttons padding. */
  private static final double BUTTON_PAD_SCALE = 0.08;

  /** The scaling factor of a buttons width. */
  private static final double BUTTON_WIDTH_SCALE = 0.23;

  /** The current level */
  private int level = 1;

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** Constructs the state manager for the given frame. */
  public AppPanel() {
    assert SwingUtilities.isEventDispatchThread();
    setPreferredSize(SIZE);
    setFocusable(true);
    setLayout(null);
    setBinds();
    changeState(menuState);
  }

  // =============================================HELPER============================================

  /**
   * Binds a set of predefined key bindings to a component.
   *
   * <p>This method maps a predefined set of key bindings that will stay in effect for the
   * applications runtime duration.
   *
   * @param comp the component to attach the key bindings to
   */
  private void setBinds() {
    int ctrl = KeyEvent.CTRL_DOWN_MASK;

    // ---------------------------------------------KEYS--------------------------------------------

    bind(this, KeyEvent.VK_X, ctrl, "Exit Game", this::dispose);
    bind(this, KeyEvent.VK_R, ctrl, "Resume Game", () -> changeState(loadState));
    bind(
        this,
        KeyEvent.VK_1,
        ctrl,
        "Level 1",
        () -> {
          level = 1;
          changeState(gameState);
        });
    bind(
        this,
        KeyEvent.VK_2,
        ctrl,
        "Level 2",
        () -> {
          level = 2;
          changeState(gameState);
        });
  }

  /**
   * Registers a keyboard shortcut for a component using Swing's key bindings, with optional
   * modifier keys.
   *
   * <p>This method maps a key press (with optional modifiers like Ctrl, Shift, Alt) to an action,
   * avoiding the need to focus the window explicitly.
   *
   * @param comp the component to attach the key binding to
   * @param keyCode the {@link KeyEvent} code of the key to bind (e.g., {@code KeyEvent.VK_W})
   * @param modifiers modifier keys to require (e.g., {@code KeyEvent.CTRL_DOWN_MASK}, or 0 for
   *     none)
   * @param actionName a unique name for the action (used internally in the {@link ActionMap})
   * @param action the code to run when the key combination is pressed
   */
  private static void bind(
      JComponent comp, int keyCode, int modifiers, String actionName, Runnable action) {
    InputMap im = comp.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
    ActionMap am = comp.getActionMap();
    im.put(KeyStroke.getKeyStroke(keyCode, modifiers), actionName);
    am.put(
        actionName,
        new AbstractAction() {
          @Override
          public void actionPerformed(ActionEvent e) {
            action.run();
          }
        });
  }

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

  /**
   * Computes the width and height of a given text string with a specific font.
   *
   * <p>This method calculates the exact dimensions that the text would occupy when rendered, using
   * {@link Font#getStringBounds(String, FontRenderContext)} for width and {@link
   * Font#getLineMetrics(String, FontRenderContext)} for height.
   *
   * @param text the text to measure
   * @param font the font used for rendering
   * @return a {@link Dimension} representing the width and height of the rendered text
   */
  private static Dimension textDimension(String text, Font font) {
    FontRenderContext frc = new FontRenderContext(null, true, true);
    int w = (int) Math.ceil(font.getStringBounds(text, frc).getWidth());
    int h = (int) Math.ceil(font.getLineMetrics(text, frc).getHeight());
    return new Dimension(w, h);
  }

  // =======================================STATE MANAGEMENT========================================

  private Runnable dispose() {
    return SwingUtilities.getWindowAncestor(this)::dispose;
  }

  /**
   * Cleans up the previous state and changes to a new state.
   *
   * <p>This method runs the {@code cleanup} Runnable to clean up the current active {@link
   * AppState}, then calls the {@code enter} method of the {@link AppState} interface to set up the
   * new state and sets the {@code cleanup} Runnable to be the clean up of the new {@link AppState}
   *
   * @param s the state to change to
   */
  private void changeState(final AppState s) {
    assert SwingUtilities.isEventDispatchThread();
    assert s != null : "s cannot be null";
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

  // =============================================STATE=============================================

  /**
   * The game state of the application, running the main game loop.
   *
   * <p>TODO
   */
  public final AppState gameState =
      () -> {
        final int w = SIZE.width; // Current screen width.
        final int h = SIZE.height; // Current screen height.
        final AppPanel panel = this; // Current panel.

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.MAIN_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // -------------------------------------------KEYS------------------------------------------

        final KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(KeyEvent.VK_SPACE, () -> changeState(pauseState), () -> {});
                setAction(KeyEvent.VK_LEFT, () -> changeState(pauseState), () -> {});
                setAction(KeyEvent.VK_RIGHT, () -> changeState(pauseState), () -> {});
                setAction(KeyEvent.VK_UP, () -> changeState(pauseState), () -> {});
                setAction(KeyEvent.VK_DOWN, () -> changeState(pauseState), () -> {});
                setAction(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK, panel::dispose, () -> {});
              }
            };

        // ------------------------------------------ENTER------------------------------------------

        return state(
            () -> {
              add(bg);
              addKeyListener(keys);
              SwingUtilities.invokeLater(this::requestFocusInWindow);
            },
            () -> {
              remove(bg);
              removeKeyListener(keys);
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
  public final AppState pauseState =
      () -> {
        final int w = SIZE.width; // Current screen width.
        final int h = SIZE.height; // Current screen height.
        final AppPanel panel = this; // Current panel.

        // -------------------------------------------KEYS------------------------------------------

        KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(KeyEvent.VK_ESCAPE, () -> changeState(gameState), () -> {});
                setAction(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK, panel::dispose, () -> {});
              }
            };

        // ------------------------------------------ENTER------------------------------------------

        return state(
            () -> {
              addKeyListener(keys);
              SwingUtilities.invokeLater(this::requestFocusInWindow);
            },
            () -> {
              removeKeyListener(keys);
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
   * The main menu state of the application.
   *
   * <p>Displays a background icon and sets up a key listener for menu controls.
   */
  public final AppState menuState =
      () -> {
        final int w = SIZE.width; // Current screen width.
        final int h = SIZE.height; // Current screen height.
        final int titlePadX = scale(w, TITLE_PAD_SCALE);
        final int titlePadY = scale(h, TITLE_PAD_SCALE);
        final int buttonPadX = scale(w, BUTTON_PAD_SCALE);
        final int buttonPadY = scale(h, BUTTON_PAD_SCALE);
        final int buttonWidth = scale(w, BUTTON_WIDTH_SCALE);
        final int buttonX = w - buttonWidth - buttonPadX;

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.MAIN_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // ------------------------------------------TITLE------------------------------------------

        final String titleText = "Some Kinda Game";
        final Font titleFont = Fonts.FONDAMENTO_REGULAR.sized(scale(h, TITLE_FONT_SCALE));
        final AppComponent titlePaint =
            g -> {
              g.setFont(titleFont);
              g.setColor(Color.BLACK);
              g.drawString(titleText, 0, g.getFontMetrics().getAscent());
            };
        final Dimension titleDm = textDimension(titleText, titleFont);
        final JComponent title = titlePaint.get(titleDm, w - titleDm.width - titlePadX, titlePadY);

        // ------------------------------------------BUTTONS----------------------------------------

        final AppButton startButton =
            new AppButton(
                Icons.START_IDLE,
                Icons.START_HOVER,
                buttonWidth,
                buttonX,
                buttonPadY + titleDm.height,
                () -> changeState(gameState));

        final AppButton loadButton =
            new AppButton(
                Icons.LOAD_IDLE,
                Icons.LOAD_HOVER,
                buttonWidth,
                buttonX,
                startButton.getY() + startButton.getHeight(),
                () -> {});

        final AppButton optionsButton =
            new AppButton(
                Icons.OPTIONS_IDLE,
                Icons.OPTIONS_HOVER,
                buttonWidth,
                buttonX,
                loadButton.getY() + loadButton.getHeight(),
                () -> {});

        final AppButton extrasButton =
            new AppButton(
                Icons.EXTRAS_IDLE,
                Icons.EXTRAS_HOVER,
                buttonWidth,
                buttonX,
                optionsButton.getY() + optionsButton.getHeight(),
                () -> {});

        final AppButton aboutButton =
            new AppButton(
                Icons.ABOUT_IDLE,
                Icons.ABOUT_HOVER,
                buttonWidth,
                buttonX,
                extrasButton.getY() + extrasButton.getHeight(),
                () -> {});

        final AppButton helpButton =
            new AppButton(
                Icons.HELP_IDLE,
                Icons.HELP_HOVER,
                buttonWidth,
                buttonX,
                aboutButton.getY() + aboutButton.getHeight(),
                () -> {});

        final AppButton quitButton =
            new AppButton(
                Icons.QUIT_IDLE,
                Icons.QUIT_HOVER,
                buttonWidth,
                buttonX,
                helpButton.getY() + helpButton.getHeight(),
                this::dispose);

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
              removeAll();
            });
      };
}
