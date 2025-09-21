package nz.ac.wgtn.swen225.lc.app;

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
  public static final Dimension SIZE = Toolkit.getDefaultToolkit().getScreenSize();

  /** The scaling factor of a titles padding. */
  static final double TITLE_PAD_SCALE = 0.04;

  /** The scaling factor of a titles font. */
  static final double MAIN_TITLE_FONT_SCALE = 0.13;

  /** The scaling factor of a titles font. */
  static final double PAUSE_TITLE_FONT_SCALE = 0.07;

  /** The scaling factor of a buttons padding. */
  static final double MAIN_BUTTON_PAD_SCALE = 0.08;

  /** The scaling factor of a buttons padding. */
  static final double PAUSE_BUTTON_PAD_SCALE = 0.04;

  /** The scaling factor of a buttons width. */
  static final double MAIN_BUTTON_WIDTH_SCALE = 0.23;

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** Constructs the state manager for the given frame. */
  public AppPanel() {
    assert SwingUtilities.isEventDispatchThread();
    setPreferredSize(SIZE);
    setFocusable(true);
    setLayout(null);
    setBinds();
    changeState(AppStates.MENU);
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
    int keyS = KeyEvent.VK_S;
    int keyR = KeyEvent.VK_R;
    int keyH = KeyEvent.VK_H;
    int key1 = KeyEvent.VK_1;
    int key2 = KeyEvent.VK_2;
    bind(this, keyX, keyCtrl, "Exit Game", this::dispose);
    bind(this, keyS, keyCtrl, "Save Game", this::dispose);
    bind(this, keyR, keyCtrl, "Resume Game", () -> changeState(AppStates.LOAD));
    bind(this, keyH, keyCtrl, "Menu", () -> changeState(AppStates.MENU));
    bind(this, key1, keyCtrl, "L1", () -> changeState(AppStates.GAME));
    bind(this, key2, keyCtrl, "L2", () -> changeState(AppStates.GAME));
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
  public static int scale(final int size, final double factor) {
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
  public static Dimension textDimension(String text, Font font) {
    FontRenderContext frc = new FontRenderContext(null, true, true);
    int w = (int) Math.ceil(font.getStringBounds(text, frc).getWidth());
    int h = (int) Math.ceil(font.getLineMetrics(text, frc).getHeight());
    return new Dimension(w, h);
  }

  // =======================================STATE MANAGEMENT========================================

  public void dispose() {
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
  public void changeState(final AppStates s) {
    assert SwingUtilities.isEventDispatchThread();
    assert s != null : "s cannot be null";
    cleanup.run(); // Cleanup previous state
    cleanup = s.state.enter(this); // Setup new state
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
  public Runnable state(final Runnable start, final Runnable stop) {
    assert start != null : "Start runnable cannot be null";
    assert stop != null : "Stop runnable cannot be null";
    start.run(); // Run state setup logic immediately
    revalidate();
    repaint();
    return stop; // Store cleanup logic
  }
}
