package nz.ac.wgtn.swen225.lc.app;

import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * The main panel of the application that manages different application states and provides key
 * bindings for user interaction.
 *
 * <p>This panel acts as the container for all content displayed in the application, delegates state
 * management to {@link AppStateManager}, and sets up reusable key bindings for controlling the
 * application (e.g., menu navigation, level selection, and exiting the game).
 *
 * @see JPanel
 * @see AppStateManager
 * @see KeyEvent
 * @author Piper Inns Hall
 */
public class AppPanel extends JPanel {

  /** The screen size of the display. */
  public static final Dimension SIZE = Toolkit.getDefaultToolkit().getScreenSize();

  /** The manager responsible for controlling the current application state. */
  public AppStateManager stateManager;

  /**
   * Constructs the main application panel.
   *
   * <p>Initializes window properties, sets the panel as focusable, applies a null layout, creates
   * the {@link AppStateManager}, transitions to the menu state, and registers default key bindings.
   *
   * <p><b>Note:</b> This constructor must be called on the Swing Event Dispatch Thread.
   *
   * @see AppStateManager
   * @see #setBinds(AppStateManager)
   * @see SwingUtilities#isEventDispatchThread()
   * @author Piper Inns Hall
   */
  public AppPanel() {
    assert SwingUtilities.isEventDispatchThread();
    setPreferredSize(SIZE);
    setFocusable(true);
    setLayout(null);

    stateManager = new AppStateManager(this);
    stateManager.toMenu();
    setBinds(stateManager);
  }

  /**
   * Safely exits the application by disposing the top-level window containing this panel.
   *
   * @see SwingUtilities#getWindowAncestor(java.awt.Component)
   * @author Piper Inns Hall
   */
  public void dispose() {
    SwingUtilities.getWindowAncestor(this).dispose();
  }

  /**
   * Registers a predefined set of key bindings for application control.
   *
   * <p>Key bindings include shortcuts for exiting, resuming, opening the menu, and selecting
   * levels. All bindings are applied to this panel and remain active for the duration of the
   * application.
   *
   * @param stateManager the {@link AppStateManager} instance used to handle state transitions
   * @see #bind(JComponent, int, int, String, Runnable)
   * @see KeyEvent
   * @author Piper Inns Hall
   */
  private void setBinds(AppStateManager stateManager) {
    int keyCtrl = KeyEvent.CTRL_DOWN_MASK;
    int keyX = KeyEvent.VK_X;
    int keyR = KeyEvent.VK_R;
    int keyH = KeyEvent.VK_H;
    int key1 = KeyEvent.VK_1;
    int key2 = KeyEvent.VK_2;
    bind(this, keyX, keyCtrl, "Exit Game", this::dispose);
    bind(this, keyR, keyCtrl, "Resume Game", stateManager::toLoad);
    bind(this, keyH, keyCtrl, "Menu", stateManager::toMenu);
    bind(
        this,
        key1,
        keyCtrl,
        "L1",
        () -> {
          stateManager.state(null);
          stateManager.toLevel("level1");
        });
    bind(
        this,
        key2,
        keyCtrl,
        "L2",
        () -> {
          stateManager.state(null);
          stateManager.toLevel("level2");
        });
  }

  /**
   * Registers a single key binding for a component using Swing's input and action maps.
   *
   * <p>Supports optional modifier keys (Ctrl, Shift, Alt) and allows mapping a key combination to a
   * {@link Runnable} action.
   *
   * @param comp the {@link JComponent} to attach the key binding to
   * @param keyCode the {@link KeyEvent} code of the key to bind (e.g., {@code KeyEvent.VK_W})
   * @param modifiers modifier keys to require (e.g., {@code KeyEvent.CTRL_DOWN_MASK}, or 0 for
   *     none)
   * @param actionName a unique name for the action (used internally in the {@link ActionMap})
   * @param action the {@link Runnable} to execute when the key combination is pressed
   * @see InputMap
   * @see ActionMap
   * @see KeyStroke
   * @see AbstractAction
   * @author Piper Inns Hall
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
}
