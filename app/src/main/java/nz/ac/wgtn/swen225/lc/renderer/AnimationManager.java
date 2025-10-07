package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.*;

public class AnimationManager {

  private final Map<Point, FadeAnimation> animations = new ConcurrentHashMap<>();
  private final Timer timer;
  private static final int INTERVAL_MS = 40;
  private static final float STEP = (float) INTERVAL_MS / 400f;
  private final Runnable repaintCallback;

  public AnimationManager(Runnable repaintCallback) {
    this.repaintCallback = repaintCallback;
    timer = new Timer(true);
    timer.scheduleAtFixedRate(
        new TimerTask() {
          @Override
          public void run() {
            update();
          }
        },
        0,
        INTERVAL_MS);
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
    boolean hasActive = !animations.isEmpty();
    animations
        .values()
        .removeIf(
            anim -> {
              anim.step(STEP);
              return anim.isFinished();
            });

    if (hasActive && repaintCallback != null) {
      repaintCallback.run();
    }
  }
}
