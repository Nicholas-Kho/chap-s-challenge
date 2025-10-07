package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import javax.swing.*;

public class FadeAnimation {
  private float alpha = 0f;
  private final ImageIcon fromIcon;
  private final ImageIcon toIcon;

  public FadeAnimation(ImageIcon fromIcon, ImageIcon toIcon) {
    this.fromIcon = fromIcon;
    this.toIcon = toIcon;
  }

  public void step(float delta) {
    alpha = Math.min(1f, alpha + delta);
  }

  public boolean isFinished() {
    return alpha >= 1f;
  }

  public void paint(Graphics2D g2, int width, int height, JComponent comp) {
    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f - alpha));
    g2.drawImage(fromIcon.getImage(), 0, 0, width, height, comp);
    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
    g2.drawImage(toIcon.getImage(), 0, 0, width, height, comp);
  }
}
