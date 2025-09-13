package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.ActionListener;
import javax.swing.Timer;

public class AppTimer extends Timer {

  private int remaining;

  public int remaining() {
    return remaining;
  }

  /**
   * @param seconds initial countdown time in seconds
   * @param tick listener called every second
   * @param timeout listener called when countdown reaches zero
   */
  public AppTimer(int seconds, ActionListener tick, Runnable timeout) {
    super(1000, tick);
    this.remaining = seconds;

    super.addActionListener(
        _ -> {
          remaining--;
          if (remaining <= 0) {
            this.stop();
            timeout.run();
          }
        });
  }
}
