package nz.ac.wgtn.swen225.lc.app;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;

/**
 * Enumeration of custom fonts used in the application.
 *
 * <p>Each enum constant loads a TrueType font resource from the application's resources directory
 * and provides a method to derive it at a specific size.
 *
 * <p>Fonts are loaded once when the enum constant is initialized, and any failure to load the font
 * will throw a runtime exception.
 *
 * @see Font
 * @author Piper Inns Hall
 */
public enum Fonts {
  /** The Fondamento Regular font. */
  FONDAMENTO_REGULAR;

  /** The loaded {@link Font} instance for this enum constant. */
  public final Font font;

  /**
   * Loads the font resource corresponding to this enum constant.
   *
   * <p>The font file is expected at {@code app/font/NAME.ttf}, where NAME is the enum constant
   * name.
   *
   * @throws IllegalStateException if the font resource cannot be found
   * @throws RuntimeException if the font cannot be loaded due to format or IO errors
   */
  Fonts() {
    String path = "app/font/" + this.name() + ".ttf";
    InputStream is = Fonts.class.getClassLoader().getResourceAsStream(path);
    if (is == null) {
      throw new IllegalStateException("Font resource not found: " + path);
    }

    try {
      font = Font.createFont(Font.TRUETYPE_FONT, is);
    } catch (FontFormatException | IllegalArgumentException | IOException e) {
      throw new RuntimeException("Failed to load font: " + path, e);
    }
  }

  /**
   * Returns a derived font with the specified size.
   *
   * @param size the desired font size
   * @return a {@link Font} object derived from this enum's font at the given size
   */
  public Font sized(float size) {
    return font.deriveFont(size);
  }
}
