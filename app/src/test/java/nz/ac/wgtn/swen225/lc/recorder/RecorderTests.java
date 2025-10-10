package nz.ac.wgtn.swen225.lc.recorder;

import static org.junit.jupiter.api.Assertions.*;

import com.google.common.reflect.TypeToken;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import nz.ac.wgtn.swen225.lc.app.ChapData;
import nz.ac.wgtn.swen225.lc.domain.*;
import org.junit.jupiter.api.Test;

public class RecorderTests {
  private record TestMoveData(String information) {}

  private Recorder<Move<TestMoveData>> createTestRecorder() {
    SerializationStrategy serializer = new GsonSerializationStrategy();
    Type listType = new TypeToken<List<Move<TestMoveData>>>() {}.getType();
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

  @Test
  void testObserverReceivesTicks() {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    AtomicInteger called = new AtomicInteger();
    testRecorder.start(tick -> called.set(tick));
    testRecorder.tick();
    assertEquals(1, called.get());
    testRecorder.stop();
  }

  @Test
  void testIdentifierIncrements() {
    Recorder<Move<TestMoveData>> testRecorder1 = createTestRecorder();
    Recorder<Move<TestMoveData>> testRecorder2 = createTestRecorder();
    assertTrue(testRecorder2.identifier() > testRecorder1.identifier());
  }

  @Test
  void testReadNonExistentReplayThrows() {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    assertThrows(
        IllegalArgumentException.class, () -> testRecorder.readJsonHistory("random1289374.json"));
  }

  @Test
  void testWriteAndReadHistoryFromJsonFile() throws IOException {
    Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
    Move<TestMoveData> move = new Move<>(10, new TestMoveData("moveAt10"));
    int recorderIdentifier = testRecorder.identifier();
    testRecorder.recordMove(10, move);
    testRecorder.writeCurrentMoveHistory();

    Recorder<Move<TestMoveData>> secondaryRecorder = createTestRecorder();
    secondaryRecorder.readJsonHistory("" + recorderIdentifier + ".json");
    assertEquals(move, secondaryRecorder.fetchMove(10));
  }

  @Test
  void testRecorderTimer() {
    RecorderTimer timer = new RecorderTimer();
    timer.increment();
    assertEquals(1, timer.tick());
  }

  @Test
  void testTimerMock() {
    TimerMock m = new TimerMock();
  }

  @Test
  void testRuntimeTypeAdapterFactory() {
    RuntimeTypeAdapterFactory<Tile> tileAdapter =
        RuntimeTypeAdapterFactory.of(Tile.class, "type")
            .registerSubtype(TreasureTile.class, "TreasureTile")
            .registerSubtype(WallTile.class, "WallTile")
            .registerSubtype(EmptyTile.class, "EmptyTile")
            .registerSubtype(ExitLockTile.class, "ExitLockTile")
            .registerSubtype(InfoTile.class, "InfoTile")
            .registerSubtype(KeyTile.class, "KeyTile")
            .registerSubtype(LockedDoorTile.class, "LockedDoorTile")
            .registerSubtype(ExitTile.class, "ExitTile");
    SerializationStrategy serializer = new GsonSerializationStrategy(tileAdapter);
    Type moveListType = new com.google.gson.reflect.TypeToken<List<Move<ChapData>>>() {}.getType();
    Recorder<Move<ChapData>> recorder = new Recorder<>(serializer, moveListType);
  }

  @Test
  void testIdentifierFileGenerates() {
    File delete = new File("identifier.txt");
    if (delete.delete()) {
      Recorder<Move<TestMoveData>> testRecorder = createTestRecorder();
      assertEquals(1, testRecorder.identifier());
    } else {
      assert false;
    }
  }
}
