package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashMap;
import java.util.Map;
import javax.swing.SwingUtilities;

/**
 * Abstract class for handling key events with optional modifier support. Supports one active key at
 * a time.
 */
public abstract class KeyStrokes implements KeyListener {
  private final Map<Integer, Runnable> actionsPressed = new HashMap<>();
  private final Map<Integer, Runnable> actionsReleased = new HashMap<>();
  private final Map<Integer, Integer> modifiers = new HashMap<>(); // stores required modifiers
  private int activeKey = -1; // -1 means no key is active

  /**
   * Sets a key action with no modifier.
   *
   * @param keyCode the key code
   * @param onPressed action to run when pressed
   * @param onReleased action to run when released
   */
  public void setAction(int keyCode, Runnable onPressed, Runnable onReleased) {
    actionsPressed.put(keyCode, onPressed);
    actionsReleased.put(keyCode, onReleased);
  }

  /**
   * Sets a key action with a required modifier (e.g., CTRL_DOWN_MASK).
   *
   * @param keyCode the key code
   * @param modifierCode the modifier mask required
   * @param onPressed action to run when pressed
   * @param onReleased action to run when released
   */
  public void setAction(int keyCode, int modifierCode, Runnable onPressed, Runnable onReleased) {
    actionsPressed.put(keyCode, onPressed);
    actionsReleased.put(keyCode, onReleased);
    modifiers.put(keyCode, modifierCode);
  }

  @Override
  public void keyTyped(KeyEvent e) {
    /* not used */
  }

  @Override
  public void keyPressed(KeyEvent e) {
    assert SwingUtilities.isEventDispatchThread();
    // only allow one key at a time
    if (activeKey == -1) {
      activeKey = e.getKeyCode();
      int requiredMod = modifiers.getOrDefault(activeKey, 0);
      // only run if required modifier is held (or no modifier required)
      if ((e.getModifiersEx() & requiredMod) == requiredMod) {
        actionsPressed.getOrDefault(activeKey, () -> {}).run();
      }
    }
  }

  @Override
  public void keyReleased(KeyEvent e) {
    assert SwingUtilities.isEventDispatchThread();
    if (activeKey == e.getKeyCode()) {
      activeKey = -1;
      actionsReleased.getOrDefault(e.getKeyCode(), () -> {}).run();
    }
  }
}
