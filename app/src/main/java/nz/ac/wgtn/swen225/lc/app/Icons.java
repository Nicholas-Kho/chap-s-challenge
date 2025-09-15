package nz.ac.wgtn.swen225.lc.app;

import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

public enum Icons {
  START_IDLE,
  START_HOVER,
  LOAD_IDLE,
  LOAD_HOVER,
  OPTIONS_IDLE,
  OPTIONS_HOVER,
  MAIN_MENU_BACKGROUND,
  BACKGROUND;

  public final ImageIcon icon;
  private final Map<String, ImageIcon> scaledCache = new HashMap<>();

  Icons() {
    URL url = Icons.class.getClassLoader().getResource("app/icons/" + this.name() + ".png");
    if (url == null) {
      throw new IllegalStateException("Resource not found: app/icons/" + this.name() + ".png");
    }
    icon = new ImageIcon(url);
  }

  public ImageIcon scaled(int width, int height) {
    String key = width + "x" + height;
    return scaledCache.computeIfAbsent(
        key,
        _ -> {
          Image scaledImage = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
          return new ImageIcon(scaledImage);
        });
  }
}
