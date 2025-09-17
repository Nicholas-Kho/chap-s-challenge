package nz.ac.wgtn.swen225.lc.app;

import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

public enum Icons {
  START,
  START_HOVER,
  LOAD,
  LOAD_HOVER,
  OPTIONS,
  OPTIONS_HOVER,
  EXTRAS,
  EXTRAS_HOVER,
  ABOUT,
  ABOUT_HOVER,
  HELP,
  HELP_HOVER,
  QUIT,
  QUIT_HOVER,
  PAUSE_MENU_BACKGROUND,
  PLAIN_BACKGROUND,
  MENU_BACKGROUND,
  LOAD_BACKGROUND,
  MAIN_MENU_BACKGROUND;

  public final ImageIcon icon;
  private final Map<String, ImageIcon> scaledCache = new HashMap<>();

  Icons() {
    URL url = Icons.class.getClassLoader().getResource("app/icons/" + this.name() + ".png");
    if (url == null) {
      throw new IllegalStateException("Resource not found: app/icons/" + this.name() + ".png");
    }
    icon = new ImageIcon(url);
  }

  /** Return a scaled version of this icon (cached) */
  public ImageIcon scaled(int width, int height) {
    String key = width + "x" + height;
    return scaledCache.computeIfAbsent(
        key,
        _ -> new ImageIcon(icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH)));
  }
}
