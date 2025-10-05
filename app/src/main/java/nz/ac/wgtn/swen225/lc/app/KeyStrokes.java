package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashMap;
import java.util.Map;
import javax.swing.SwingUtilities;

/**
 * Handles key events with optional modifier support. Executes Runnables assigned via {@link
 * #setAction(int, Runnable, Runnable)} when keys are pressed or released.
 */
public class KeyStrokes implements KeyListener {

  /** Maps key codes to actions executed when the key is pressed. */
  private final Map<Integer, Runnable> actionsPressed = new HashMap<>();

  /** Maps key codes to actions executed when the key is released. */
  private final Map<Integer, Runnable> actionsReleased = new HashMap<>();

  /** Maps key codes to required modifier masks (e.g., CTRL_DOWN_MASK). */
  private final Map<Integer, Integer> modifiers = new HashMap<>();

  /**
   * Sets a key action without a modifier.
   *
   * @param keyCode the key code (e.g., KeyEvent.VK_UP)
   * @param onPressed Runnable to execute when the key is pressed
   * @param onReleased Runnable to execute when the key is released
   */
  public void setAction(int keyCode, Runnable onPressed, Runnable onReleased) {
    actionsPressed.put(keyCode, onPressed);
    actionsReleased.put(keyCode, onReleased);
  }

  /**
   * Sets a key action with a required modifier (e.g., CTRL_DOWN_MASK).
   *
   * @param keyCode the key code
   * @param modifierCode the modifier mask required for the action
   * @param onPressed Runnable to execute when the key is pressed
   * @param onReleased Runnable to execute when the key is released
   */
  public void setAction(int keyCode, int modifierCode, Runnable onPressed, Runnable onReleased) {
    actionsPressed.put(keyCode, onPressed);
    actionsReleased.put(keyCode, onReleased);
    modifiers.put(keyCode, modifierCode);
  }

  @Override
  public void keyTyped(KeyEvent e) {
    // Not used
  }

  /**
   * Executes the "onPressed" Runnable for the pressed key, if any, and if required modifiers match.
   *
   * @param e the KeyEvent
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
   * Executes the "onReleased" Runnable for the released key, if any.
   *
   * @param e the KeyEvent
   */
  @Override
  public void keyReleased(KeyEvent e) {
    assert SwingUtilities.isEventDispatchThread();

    actionsReleased.getOrDefault(e.getKeyCode(), () -> {}).run();
  }
}
