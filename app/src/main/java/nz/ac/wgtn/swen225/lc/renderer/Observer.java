package nz.ac.wgtn.swen225.lc.renderer;

public interface Observer<A extends Integer> {
  void update(A a);
}
