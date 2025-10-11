package nz.ac.wgtn.swen225.lc.recorder;

/**
 * Observer for the Recorder module. Pass in an int, can be used to determine the number of moves to
 * move forward.
 *
 * @param <A>
 * @author Nick Kho 300664178
 */
public interface Observer<A extends Integer> {
  void update(A a);
}
