package nz.ac.wgtn.swen225.lc.fuzz;

import java.util.Random;
import java.util.concurrent.TimeUnit;
import nz.ac.wgtn.swen225.lc.app.*;
import nz.ac.wgtn.swen225.lc.domain.*;
import org.junit.jupiter.api.Test;

public class FuzzTest {
  private RandomGenerator generator = new RandomGenerator();
  Random random = new Random();

  @Test
  public void testLevel1() {
    AppController controller = new AppController("level1");
    GameModel model = controller.model();

    long endTime = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(60);
    int testIteration = 0;
    while (System.currentTimeMillis() < endTime) {
      Direction[] testDir = generator.generate();

      int strategy = random.nextInt(2);

      switch (strategy) {
        case 0 -> generator.generate(); // Generate random directions
        case 1 -> testDir = generator.generate(20, 50);
        default -> testDir = generator.generate();
      }
      try {
        for (Direction d : testDir) {
          model.setDirection(d); // Tests direction randomly
          controller.tick();
        }
      } catch (IllegalArgumentException | IllegalStateException e) {
        // ignore expected invalid moves (walking into walls, etc.)
      } catch (NullPointerException | AssertionError e) {
        // unexpected invariant violation -> fail the test
        throw e;
      }

      try {
        Thread.sleep(20);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
  }

  @Test
  public void testLevel2() {
    //    AppController controller = new AppController("level2");
    //    GameModel model = controller.model();
    //
    //    long endTime = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(10);
    //
    //    while (System.currentTimeMillis() < endTime) {
    //      Direction[] testDir = generator.generate();
    //      try {
    //        for (Direction d : testDir) {
    //          model.setDirection(d);
    //          controller.tick();
    //        }
    //      } catch (IllegalArgumentException | IllegalStateException e) {
    //        // ignore expected invalid moves
    //      } catch (NullPointerException | AssertionError e) {
    //        // unexpected invariant violation -> fail the test
    //        throw e;
    //      }
    //
    //      try {
    //        Thread.sleep(20);
    //      } catch (InterruptedException e) {
    //        Thread.currentThread().interrupt();
    //      }
    //    }
  }
}
