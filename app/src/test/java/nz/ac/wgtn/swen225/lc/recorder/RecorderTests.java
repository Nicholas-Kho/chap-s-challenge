package nz.ac.wgtn.swen225.lc.recorder;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.common.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import org.junit.jupiter.api.Test;

public class RecorderTests {
  private record TestMoveData(String information) {}

  private Recorder<Move<TestMoveData>> createTestRecorder() {
    SerializationStrategy serializer = new GsonSerializationStrategy();
    Type listType = new TypeToken<List<TestMoveData>>() {}.getType();
    return new Recorder<Move<TestMoveData>>(serializer, listType);
  }

  @Test
  void testRecordMove() {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    Move<TestMoveData> move = new Move<>(10, new TestMoveData("moveAt10"));
    testRecorder.recordMove(10, move);
    assertEquals(move, testRecorder.fetchMove(10));
  }

  @Test
  void testRecordMoveOrder() {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    Move<TestMoveData> move10 = new Move<>(10, new TestMoveData("moveAt10"));
    Move<TestMoveData> move20 = new Move<>(20, new TestMoveData("moveAt20"));
    testRecorder.recordMove(10, move10);
    testRecorder.recordMove(20, move20);
    assertEquals(move10.move(), testRecorder.fetchMove(10).move());
    assertEquals(move20.move(), testRecorder.fetchMove(20).move());
  }

  @Test
  void testSpeedUpReducesDelay() {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    int oldDelay = testRecorder.timer().getDelay();
    testRecorder.speedUp();
    testRecorder.speedUp();
    int newDelay = testRecorder.timer().getDelay();
    assert (newDelay < oldDelay) : newDelay + ", " + oldDelay;
  }

  @Test
  void testSpeedUpIncreasesDelay() {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    int oldDelay = testRecorder.timer().getDelay();
    testRecorder.speedDown();
    int newDelay = testRecorder.timer().getDelay();
    assert (newDelay > oldDelay);
  }

  @Test
  void testUpperSpeedLimits() {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    for (int i = 0; i < 10; i++) {
      testRecorder.speedUp();
    }
    double maxSpeed = testRecorder.getSpeedValues().get(testRecorder.getSpeedValues().size() - 1);
    assertEquals(maxSpeed, testRecorder.getSpeedValues().get(testRecorder.getSpeedIndex()));
  }

  @Test
  void testLowerSpeedLimits() {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    for (int i = 0; i < 10; i++) {
      testRecorder.speedDown();
    }
    double minSpeed = testRecorder.getSpeedValues().get(0);
    assertEquals(minSpeed, testRecorder.getSpeedValues().get(testRecorder.getSpeedIndex()));
  }

  @Test
  void testHigherAndLowerSpeedLimits() {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    for (int i = 0; i < 10; i++) {
      testRecorder.speedUp();
    }
    double maxSpeed = testRecorder.getSpeedValues().get(testRecorder.getSpeedValues().size() - 1);
    assertEquals(maxSpeed, testRecorder.getSpeedValues().get(testRecorder.getSpeedIndex()));
    for (int i = 0; i < 10; i++) {
      testRecorder.speedDown();
    }
    double minSpeed = testRecorder.getSpeedValues().get(0);
    assertEquals(minSpeed, testRecorder.getSpeedValues().get(testRecorder.getSpeedIndex()));
  }
}
