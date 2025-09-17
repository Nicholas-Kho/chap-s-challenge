package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.font.FontRenderContext;
import java.util.function.Function;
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

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** TODO: Placeholder used to store a snapshot of the current game being played. */
  // private Game currentGame;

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
    int keyCtrl = KeyEvent.CTRL_DOWN_MASK;
    int keyX = KeyEvent.VK_X;
    int keyR = KeyEvent.VK_R;
    int keyH = KeyEvent.VK_H;
    int key1 = KeyEvent.VK_1;
    int key2 = KeyEvent.VK_2;
    Function<Integer, Runnable> level =
        _ ->
            () -> {
              /*currentGame = new Game(i); */
              changeState(gameState);
            };

    bind(this, keyX, keyCtrl, "Exit Game", this::dispose);
    bind(this, keyR, keyCtrl, "Resume Game", () -> changeState(loadState));
    bind(this, keyH, keyCtrl, "Menu", () -> changeState(menuState));
    bind(this, key1, keyCtrl, "L1", level.apply(1));
    bind(this, key2, keyCtrl, "L2", level.apply(2));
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

  private void dispose() {
    SwingUtilities.getWindowAncestor(this).dispose();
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

        // Game game = (currentGame != null) ? currentGame : (currentGame = new Game(level));

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.PLAIN_BACKGROUND.scaled(w, h));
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

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.PAUSE_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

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
              add(bg);
              addKeyListener(keys);
              SwingUtilities.invokeLater(this::requestFocusInWindow);
            },
            () -> {
              removeAll();
              removeKeyListener(keys);
            });
      };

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
   * The replay state of the application.
   *
   * <p>Replays a recorded game session, controlled by the Recorder module.
   *
   * <p>TODO
   */
  public final AppState loadState =
      () -> {
        final int w = SIZE.width; // Current screen width.
        final int h = SIZE.height; // Current screen height.

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.LOAD_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // ------------------------------------------ENTER------------------------------------------

        return state(
            () -> {
              add(bg);
            },
            () -> {
              removeAll();
            });
      };

  /**
   * The options state of the application.
   *
   * <p>
   *
   * <p>TODO
   */
  public final AppState optionsState =
      () -> {
        final int w = SIZE.width; // Current screen width.
        final int h = SIZE.height; // Current screen height.

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // ------------------------------------------ENTER------------------------------------------

        return state(
            () -> {
              add(bg);
            },
            () -> {
              removeAll();
            });
      };

  /**
   * The replay state of the application.
   *
   * <p>
   *
   * <p>TODO
   */
  public final AppState replayState =
      () -> {
        final int w = SIZE.width; // Current screen width.
        final int h = SIZE.height; // Current screen height.

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.LOAD_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // ------------------------------------------ENTER------------------------------------------

        return state(
            () -> {
              add(bg);
            },
            () -> {
              removeAll();
            });
      };

  /**
   * The replay state of the application.
   *
   * <p>
   *
   * <p>TODO
   */
  public final AppState aboutState =
      () -> {
        final int w = SIZE.width; // Current screen width.
        final int h = SIZE.height; // Current screen height.

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // ------------------------------------------ENTER------------------------------------------

        return state(
            () -> {
              add(bg);
            },
            () -> {
              removeAll();
            });
      };

  /**
   * The help state of the application.
   *
   * <p>Displays game instructions and controls.
   *
   * <p>TODO
   */
  public final AppState helpState =
      () -> {
        final int w = SIZE.width; // Current screen width.
        final int h = SIZE.height; // Current screen height.

        // ----------------------------------------BACKGROUND---------------------------------------

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // ------------------------------------------ENTER------------------------------------------

        return state(
            () -> {
              add(bg);
            },
            () -> {
              removeAll();
            });
      };

  /**
   * The main menu state of the application.
   *
   * <p>Displays a background icon and sets up a key listener for menu controls.
   */
  public final AppState menuState =
      () -> {
        final int w = SIZE.width; // Current screen width.
        final int h = SIZE.height; // Current screen height.
        final int tPadX = scale(w, TITLE_PAD_SCALE);
        final int tPadY = scale(h, TITLE_PAD_SCALE);
        final int bPadX = scale(w, BUTTON_PAD_SCALE);
        final int bPadY = scale(h, BUTTON_PAD_SCALE);
        final int bW = scale(w, BUTTON_WIDTH_SCALE);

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
        final JComponent title = titlePaint.get(titleDm, w - titleDm.width - tPadX, tPadY);

        // ------------------------------------------BUTTONS----------------------------------------

        int x = w - bW - bPadX, y = bPadY + titleDm.height;
        Runnable run = () -> {};

        run = () -> changeState(gameState);
        final AppButton startB = new AppButton(Icons.START, Icons.START_HOVER, bW, x, y, run);

        run = () -> changeState(loadState);
        y = startB.getY() + startB.getHeight();
        final AppButton loadB = new AppButton(Icons.LOAD, Icons.LOAD_HOVER, bW, x, y, run);

        run = () -> changeState(optionsState);
        y = loadB.getY() + loadB.getHeight();
        final AppButton optsB = new AppButton(Icons.OPTIONS, Icons.OPTIONS_HOVER, bW, x, y, run);

        run = () -> changeState(replayState);
        y = optsB.getY() + optsB.getHeight();
        final AppButton extrasB = new AppButton(Icons.EXTRAS, Icons.EXTRAS_HOVER, bW, x, y, run);

        run = () -> changeState(aboutState);
        y = extrasB.getY() + extrasB.getHeight();
        final AppButton aboutB = new AppButton(Icons.ABOUT, Icons.ABOUT_HOVER, bW, x, y, run);

        run = () -> changeState(helpState);
        y = aboutB.getY() + aboutB.getHeight();
        final AppButton helpB = new AppButton(Icons.HELP, Icons.HELP_HOVER, bW, x, y, run);

        run = this::dispose;
        y = helpB.getY() + helpB.getHeight();
        final AppButton quitB = new AppButton(Icons.QUIT, Icons.QUIT_HOVER, bW, x, y, run);

        // ------------------------------------------ENTER------------------------------------------

        return state(
            () -> {
              add(title);
              add(startB);
              add(loadB);
              add(optsB);
              add(extrasB);
              add(aboutB);
              add(helpB);
              add(quitB);
              add(bg);
            },
            () -> {
              removeAll();
            });
      };
}
