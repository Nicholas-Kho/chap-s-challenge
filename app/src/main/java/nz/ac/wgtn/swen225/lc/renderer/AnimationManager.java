package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.*;

public class AnimationManager {

  private final Map<Point, FadeAnimation> animations = new ConcurrentHashMap<>();
  private final Timer timer;
  private static final int INTERVAL_MS = 40;
  private static final float STEP = (float) INTERVAL_MS / 400f;

  public AnimationManager() {
    timer = new Timer(INTERVAL_MS, e -> update());
    timer.start();
  }

  public void startFade(Point cell, ImageIcon fromIcon, ImageIcon toIcon) {
    animations.put(cell, new FadeAnimation(fromIcon, toIcon));
  }

  public void paintTile(
      Graphics2D g2,
      int row,
      int col,
      ImageIcon normalIcon,
      int width,
      int height,
      JComponent comp) {

    FadeAnimation anim = animations.get(new Point(col, row));
    if (anim != null) {
      anim.paint(g2, width, height, comp);
    } else {
      g2.setComposite(AlphaComposite.SrcOver);
      g2.drawImage(normalIcon.getImage(), 0, 0, width, height, comp);
    }
  }

  private void update() {
    animations
        .values()
        .removeIf(
            anim -> {
              anim.step(STEP);
              return anim.isFinished();
            });
  }
}
