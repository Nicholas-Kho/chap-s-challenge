package nz.ac.wgtn.swen225.lc.fuzz;

import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import nz.ac.wgtn.swen225.lc.app.*;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

public class FuzzTest {

  @Test
  @Timeout(value = 60, unit = TimeUnit.SECONDS)
  public void testLevel1() throws Exception {
    AtomicReference<AppPanel> panelRef = new AtomicReference<>();
    AtomicReference<AppStateManager> managerRef = new AtomicReference<>();

    // Initialize Swing components on EDT
    SwingUtilities.invokeAndWait(
        () -> {
          AppPanel panel = new AppPanel();
          AppStateManager manager = new AppStateManager(panel);
          panelRef.set(panel);
          managerRef.set(manager);

          manager.toLevel1(); // start Level 1
        });

    AppStateManager manager = managerRef.get();
    AppPanel panel = panelRef.get();
    AppGameState gameState = manager.state();

    Random random = new Random();
    long endTime = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(60);

    Direction[] directions = Direction.values();

    while (System.currentTimeMillis() < endTime) {
      Direction dir = directions[random.nextInt(directions.length)];
      try {
        gameState.move(dir);
        System.out.println("Testing:");
      } catch (IllegalArgumentException | IllegalStateException e) {
        // ignore expected invalid moves (walking into walls, etc.)
      } catch (NullPointerException | AssertionError e) {
        // unexpected invariant violation -> fail the test
        throw e;
      }

      Thread.sleep(20);
    }
  }
}
