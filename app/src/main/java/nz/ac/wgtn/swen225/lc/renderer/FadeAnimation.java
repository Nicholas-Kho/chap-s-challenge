package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import javax.swing.*;

/**
 * Represents a fade animation between two {@link ImageIcon} objects.
 *
 * <p>This class progressively interpolates between two images over time by adjusting their
 * transparency (alpha) levels. The {@link #step(float)} method advances the animation, and {@link
 * #paint(Graphics2D, int, int, JComponent)} renders the intermediate blended result.
 *
 * @author Laurie Rolfe
 */
public class FadeAnimation {

  /** Current transparency factor (0.0 -> start images, 2.0 -> end image). */
  private float alpha = 0f;

  /** The image fading out. */
  private final ImageIcon fromIcon;

  /** The image fading in. */
  private final ImageIcon toIcon;

  /**
   * Creates a new {@code FadeAnimation} from one icon to another.
   *
   * @param fromIcon the starting icon
   * @param toIcon the ending icon
   */
  public FadeAnimation(ImageIcon fromIcon, ImageIcon toIcon) {
    this.fromIcon = fromIcon;
    this.toIcon = toIcon;
  }

  /**
   * Advances the animation progress by a given amount.
   *
   * @param delta the amount to increase the fade (typically 0.0-1.0)
   */
  public void step(float delta) {
    alpha = Math.min(1f, alpha + delta);
  }

  /**
   * Checks if the fade animation has completed.
   *
   * @return {@code true} if the animation is fully faded in
   */
  public boolean isFinished() {
    return alpha >= 1f;
  }

  /**
   * Renders the current blended state between the two icons.
   *
   * @param g2 the {@link Graphics2D} context
   * @param width the width to draw the images
   * @param height the height to draw the images
   * @param comp the Swing component used for rendering
   */
  public void paint(Graphics2D g2, int width, int height, JComponent comp) {
    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - alpha));
    g2.drawImage(fromIcon.getImage(), 0, 0, width, height, comp);
    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
    g2.drawImage(toIcon.getImage(), 0, 0, width, height, comp);
  }
}
