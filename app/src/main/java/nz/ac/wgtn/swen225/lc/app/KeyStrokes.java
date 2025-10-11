package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashMap;
import java.util.Map;
import javax.swing.SwingUtilities;

/**
 * Handles key events and allows assigning {@link Runnable} actions to key presses and releases,
 * optionally requiring specific modifier keys (e.g., CTRL, SHIFT).
 *
 * <p>This class implements {@link KeyListener} and executes the assigned actions on the Swing Event
 * Dispatch Thread (EDT), ensuring thread-safe interaction with Swing components.
 *
 * <p>Key actions can be assigned via {@link #setAction(int, Runnable, Runnable)} for simple key
 * bindings, or {@link #setAction(int, int, Runnable, Runnable)} when a modifier is required.
 *
 * @see KeyListener
 * @see SwingUtilities
 * @author Piper Inns Hall
 */
public class KeyStrokes implements KeyListener {

  /** Maps key codes to actions executed when the key is pressed. */
  private final Map<Integer, Runnable> actionsPressed = new HashMap<>();

  /** Maps key codes to actions executed when the key is released. */
  private final Map<Integer, Runnable> actionsReleased = new HashMap<>();

  /** Maps key codes to required modifier masks (e.g., CTRL_DOWN_MASK). */
  private final Map<Integer, Integer> modifiers = new HashMap<>();

  /**
   * Assigns a key action without requiring any modifiers.
   *
   * @param keyCode the key code (e.g., {@link KeyEvent#VK_UP})
   * @param onPressed the {@link Runnable} to execute when the key is pressed
   * @param onReleased the {@link Runnable} to execute when the key is released
   * @see #setAction(int, int, Runnable, Runnable)
   * @author Piper Inns Hall
   */
  public void setAction(int keyCode, Runnable onPressed, Runnable onReleased) {
    actionsPressed.put(keyCode, onPressed);
    actionsReleased.put(keyCode, onReleased);
  }

  /**
   * Assigns a key action that requires a specific modifier key.
   *
   * <p>The action is executed only if the specified modifier (e.g., {@link
   * KeyEvent#CTRL_DOWN_MASK}) is held down while pressing the key.
   *
   * @param keyCode the key code
   * @param modifierCode the modifier mask required for the action
   * @param onPressed the {@link Runnable} to execute when the key is pressed
   * @param onReleased the {@link Runnable} to execute when the key is released
   * @see #setAction(int, Runnable, Runnable)
   * @author Piper Inns Hall
   */
  public void setAction(int keyCode, int modifierCode, Runnable onPressed, Runnable onReleased) {
    actionsPressed.put(keyCode, onPressed);
    actionsReleased.put(keyCode, onReleased);
    modifiers.put(keyCode, modifierCode);
  }

  /**
   * {@inheritDoc}
   *
   * <p>This implementation does nothing, as typed events are not used by this class.
   *
   * @param e the KeyEvent
   * @author Piper Inns Hall
   */
  @Override
  public void keyTyped(KeyEvent e) {
    // Not used
  }

  /**
   * Handles key press events.
   *
   * <p>Executes the "onPressed" action assigned to the key, if any, provided that the required
   * modifier (if specified) is also pressed. Actions are executed on the EDT.
   *
   * @param e the KeyEvent representing the key press
   * @see #setAction(int, Runnable, Runnable)
   * @see #setAction(int, int, Runnable, Runnable)
   * @author Piper Inns Hall
   */
  @Override
  public void keyPressed(KeyEvent e) {
    assert SwingUtilities.isEventDispatchThread();

    int key = e.getKeyCode();
    int requiredMod = modifiers.getOrDefault(key, 0);
    if ((e.getModifiersEx() & requiredMod) == requiredMod) {
      actionsPressed.getOrDefault(key, () -> {}).run();
    }
  }

  /**
   * Handles key release events.
   *
   * <p>Executes the "onReleased" action assigned to the key, if any. Actions are executed on the
   * EDT.
   *
   * @param e the KeyEvent representing the key release
   * @see #setAction(int, Runnable, Runnable)
   * @see #setAction(int, int, Runnable, Runnable)
   * @author Piper Inns Hall
   */
  @Override
  public void keyReleased(KeyEvent e) {
    assert SwingUtilities.isEventDispatchThread();

    actionsReleased.getOrDefault(e.getKeyCode(), () -> {}).run();
  }
}
