package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.KeyEvent;
import java.util.List;

class AppController extends KeyStrokes {
  AppController(List<Integer> keys) {
    setAction(
        KeyEvent.VK_W,
        () -> System.out.println("Hello World!"),
        () -> System.out.println("Goodbye World"));
  }
}
