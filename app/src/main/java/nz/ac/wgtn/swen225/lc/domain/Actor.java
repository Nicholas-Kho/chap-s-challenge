package nz.ac.wgtn.swen225.lc.domain;

import java.awt.Point;

public sealed interface Actor permits Chap {
  abstract Actor move(Point nextPos);
}
