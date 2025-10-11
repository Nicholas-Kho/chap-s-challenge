package nz.ac.wgtn.swen225.lc.app;

import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

/**
 * Enumeration of image icons used in the application.
 *
 * <p>Each enum constant loads an icon from the {@code app/icons/} resource directory and provides a
 * method to return a cached scaled version.
 *
 * <p>The scaled icons are cached for efficiency and re-used on repeated calls to {@link
 * #scaled(int, int)}.
 *
 * @see ImageIcon
 * @author Piper Inns Hall
 */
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

  /** The original unscaled icon. */
  public final ImageIcon icon;

  /** Cache for scaled icons to improve performance. */
  private final Map<String, ImageIcon> scaledCache = new HashMap<>();

  /**
   * Loads the icon from the resource path {@code app/icons/NAME.png}, where NAME is the enum
   * constant name.
   *
   * @throws IllegalStateException if the resource cannot be found
   */
  Icons() {
    URL url = Icons.class.getClassLoader().getResource("app/icons/" + this.name() + ".png");
    if (url == null) {
      throw new IllegalStateException("Resource not found: app/icons/" + this.name() + ".png");
    }
    icon = new ImageIcon(url);
  }

  /**
   * Returns a scaled version of this icon.
   *
   * <p>The scaled icons are cached, so repeated requests for the same width and height will return
   * the cached version instead of creating a new scaled image.
   *
   * @param width desired width of the icon
   * @param height desired height of the icon
   * @return a scaled {@link ImageIcon} of this icon
   */
  public ImageIcon scaled(int width, int height) {
    String key = width + "x" + height;
    return scaledCache.computeIfAbsent(
        key,
        _ -> new ImageIcon(icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH)));
  }
}
