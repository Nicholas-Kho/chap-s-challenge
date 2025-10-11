package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.ActionListener;
import javax.swing.Timer;

/**
 * A countdown timer that ticks once per second and executes a timeout action when the countdown
 * reaches zero.
 *
 * <p>Extends {@link javax.swing.Timer} and adds the ability to track remaining seconds and run a
 * {@link Runnable} when the countdown completes.
 *
 * @see Timer
 * @author Piper Inns Hall
 */
public class AppTimer extends Timer {

  /** Remaining seconds in the countdown. */
  private int remaining;

  /**
   * Returns the number of seconds remaining in the countdown.
   *
   * @return the remaining countdown time in seconds
   */
  public int remaining() {
    return remaining;
  }

  /**
   * Constructs an {@code AppTimer} with the specified countdown duration, tick listener, and
   * timeout action.
   *
   * @param seconds the initial countdown time in seconds
   * @param tick an {@link ActionListener} called every second as the timer ticks
   * @param timeout a {@link Runnable} called once when the countdown reaches zero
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
