package nz.ac.wgtn.swen225.lc.recorder;

/** The type Recorder timer. */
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
