package nz.ac.wgtn.swen225.lc.recorder;

/** Recorder timer for counting ticks. * @author Nick Kho 300664178 */
public class RecorderTimer {
  /** The Tick. */
  public int tick;

  /** Instantiates a new Recorder timer. */
  public RecorderTimer() {
    tick = 0;
  }

  /** Increment. */
  public void increment() {
    tick++;
  }

  /**
   * Tick int.
   *
   * @return the int
   */
  public int tick() {
    return tick;
  }
}
