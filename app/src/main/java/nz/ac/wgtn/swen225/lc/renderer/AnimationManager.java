package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import javax.swing.*;

/**
 * Manages visual animations in the renderer, such as smooth fading transition between two tile
 * states or icons.
 *
 * <p>This class maintains a map of active animations and periodically updates their progress using
 * a {@link Timer}. It calls a repaint callback to refresh the rendering panel whenever an animation
 * step occurs.
 *
 * @author Laurie Rolfe
 */
public class AnimationManager {

  /** Active animations mapped by their tile cell positions. */
  private final Map<Point, FadeAnimation> animations = new ConcurrentHashMap<>();

  /** Timer used to update animations at fixed intervals. */
  private final Timer timer;

  /** Update interval for the animation timer (in milliseconds). */
  private static final int INTERVAL_MS = 40;

  /** Amount to increment animation progress each step. */
  private static final float STEP = (float) INTERVAL_MS / 400f;

  /** Callback used to request a repaint of the rendering panel. */
  private final Runnable repaintCallback;

  /**
   * Constructs an (@code AnimationManager} that updates animation on a timer.
   *
   * @param repaintCallback a callback (e.g. {@link JComponent#repaint()}) used to refresh the
   *     display when animations are active
   */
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

  /**
   * Starts a fade transition animation between two icons at a specific grid cell.
   *
   * @param cell the grid position where the animation occurs
   * @param fromIcon the starting icon
   * @param toIcon the target icon after fading
   */
  public void startFade(Point cell, ImageIcon fromIcon, ImageIcon toIcon) {
    animations.put(cell, new FadeAnimation(fromIcon, toIcon));
  }

  /**
   * Paints a tile, either normally or with an active fade animation.
   *
   * @param g2 the {@link Graphics2D} context to paint on
   * @param row the tile row index
   * @param col the tile column index
   * @param normalIcon the icon to draw if no animation is active
   * @param width the width of the tile
   * @param height the height of the tile
   * @param comp the Swing component to use for rendering images
   */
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

  /**
   * Updates all active animations, advancing their progress and removing finished ones. Triggers a
   * repaint if any animation is still active.
   */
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
