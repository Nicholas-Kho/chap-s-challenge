package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.*;
import org.junit.jupiter.api.Test;

public class ChapTest {
  @Test
  public void testChapMove() {
    Chap chap = new Chap(new Point(0, 0));
    Chap moved = (Chap) chap.move(new Point(1, 1));
    assertEquals(new Point(1, 1), moved.position());
  }
}
