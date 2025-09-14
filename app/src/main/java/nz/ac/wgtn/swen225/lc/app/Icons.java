package nz.ac.wgtn.swen225.lc.app;

import java.net.URL;
import javax.swing.ImageIcon;

public enum Icons {
  // ZERO,
  // ONE,
  // TWO,
  // THREE,
  // FOUR,
  // FIVE,
  // SIX,
  // SEVEN,
  // EIGHT,
  // NINE,
  BACKGROUND;

  public final ImageIcon icon;

  Icons() {
    URL url = Icons.class.getClassLoader().getResource("app/" + this.name() + ".png");
    if (url == null) {
      throw new IllegalStateException("Resource not found: app/" + this.name() + ".png");
    }
    this.icon = new ImageIcon(url);
  }
}
