package nz.ac.wgtn.swen225.lc.app;

import java.awt.Font;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;

public enum Fonts {
  FONDAMENTO_REGULAR;

  public final Font font;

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

  /** Convenience method to derive a font at a specific size */
  public Font sized(float size) {
    return font.deriveFont(size);
  }
}
