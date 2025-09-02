package test.nz.ac.wgtn.swen225.lc.fuzz;

import nz.ac.wgtn.swen225.lc.app.Main;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FuzzTest {
    @Test void appHasAGreeting() {
        Main classUnderTest = new Main();
        assertNotNull(classUnderTest.getGreeting(), "app should have a greeting");
    }

  @Test
  void testLevel1() {
  }

  @Test
  void testLevel2() {
  }
}

