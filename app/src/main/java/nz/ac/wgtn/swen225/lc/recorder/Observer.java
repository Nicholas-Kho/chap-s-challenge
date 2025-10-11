package nz.ac.wgtn.swen225.lc.recorder;

public interface Observer<A extends Integer> {
  void update(A a);
}
