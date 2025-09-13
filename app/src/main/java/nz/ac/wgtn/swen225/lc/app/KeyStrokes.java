package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashMap;
import java.util.Map;
import javax.swing.SwingUtilities;

public abstract class KeyStrokes implements KeyListener {
  private final Map<Integer, Runnable> actionsPressed = new HashMap<>();
  private final Map<Integer, Runnable> actionsReleased = new HashMap<>();
  private int activeKey = -1; // -1 means no key is active

  public void setAction(int keyCode, Runnable onPressed, Runnable onReleased) {
    actionsPressed.put(keyCode, onPressed);
    actionsReleased.put(keyCode, onReleased);
  }

  @Override
  public void keyTyped(KeyEvent e) {}

  @Override
  public void keyPressed(KeyEvent e) {
    assert SwingUtilities.isEventDispatchThread();
    // only allow one key at a time
    if (activeKey == -1) {
      activeKey = e.getKeyCode();
      actionsPressed.getOrDefault(e.getKeyCode(), () -> {}).run();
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
