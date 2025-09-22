package nz.ac.wgtn.swen225.lc.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.*;
import org.junit.jupiter.api.Test;

public class ChapTest {
  @Test
  void testInitialPosition() {
    Point start = new Point(0, 0);
    Chap chap = new Chap(start);
    assertEquals(start, chap.getPosition(), "Chap should start at the initial position");
  }

  @Test
  void testSetPosition() {
    Point start = new Point(0, 0);
    Chap chap = new Chap(start);
    Point newPosition = new Point(1, 1);
    chap.setPosition(newPosition);
    assertEquals(newPosition, chap.getPosition(), "Chap's position should be updated");
  }

  @Test
  void testCollectKey() {
    Chap chap = new Chap(new Point(0, 0));
    chap.collectKey(KeyColor.RED);
    assertTrue(chap.hasKey(KeyColor.RED), "Chap should have collected the RED key");
    assertFalse(chap.hasKey(KeyColor.BLUE), "Chap should not have the BLUE key");
  }

  @Test
  void testCollectTreasure() {
    Chap chap = new Chap(new Point(0, 0));
    assertEquals(0, chap.getTreasuresCollected(), "Chap should start with 0 treasures");
    chap.collectTreasure();
    assertEquals(1, chap.getTreasuresCollected(), "Chap should have collected 1 treasure");
    chap.collectTreasure();
    assertEquals(2, chap.getTreasuresCollected(), "Chap should have collected 2 treasures");
  }
}
