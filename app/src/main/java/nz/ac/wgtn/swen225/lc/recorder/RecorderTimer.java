package nz.ac.wgtn.swen225.lc.recorder;

/** */
public class RecorderTimer {
  public int tick;

  public RecorderTimer() {
    tick = 0;
  }

  public void increment() {
    tick++;
  }

  public int tick() {
    return tick;
  }
}
