package nz.ac.wgtn.swen225.lc.app;

import java.net.URL;
import javax.swing.ImageIcon;

public enum Icons {
  START_IDLE,
  START_HOVER,
  MAIN_MENU_BACKGROUND,
  BACKGROUND;

  public final ImageIcon icon;

  Icons() {
    URL url = Icons.class.getClassLoader().getResource("app/icons/" + this.name() + ".png");
    if (url == null) {
      throw new IllegalStateException("Resource not found: app/icons/" + this.name() + ".png");
    }
    this.icon = new ImageIcon(url);
  }
}
