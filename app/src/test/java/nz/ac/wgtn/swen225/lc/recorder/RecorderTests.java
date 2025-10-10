package nz.ac.wgtn.swen225.lc.recorder;

import static org.junit.jupiter.api.Assertions.*;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import nz.ac.wgtn.swen225.lc.app.ChapData;
import nz.ac.wgtn.swen225.lc.domain.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class RecorderTests {
  private record TestMoveData(String information) {}

  private Recorder<Move<TestMoveData>> createTestRecorder() {
    SerializationStrategy serializer = new GsonSerializationStrategy();
    Type listType = new TypeToken<List<Move<TestMoveData>>>() {}.getType();
    return new Recorder<Move<TestMoveData>>(serializer, listType, "test");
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
    Recorder<Move<ChapData>> recorder = new Recorder<>(serializer, moveListType, "test");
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

  private Gson gson;
  private RuntimeTypeAdapterFactory<Animal> factory;

  // --- Helper Classes for Testing ---
  interface Animal {
    String getName();
  }

  static class Dog implements Animal {
    String name;
    int barkVolume;

    Dog(String name, int barkVolume) {
      this.name = name;
      this.barkVolume = barkVolume;
    }

    @Override
    public String getName() {
      return name;
    }
  }

  static class Cat implements Animal {
    String name;
    int lives;

    Cat(String name, int lives) {
      this.name = name;
      this.lives = lives;
    }

    @Override
    public String getName() {
      return name;
    }
  }

  @BeforeEach
  void setup() {
    factory =
        RuntimeTypeAdapterFactory.of(Animal.class, "type")
            .registerSubtype(Dog.class, "Dog")
            .registerSubtype(Cat.class, "Cat");
    gson = new GsonBuilder().registerTypeAdapterFactory(factory).create();
  }

  // --- Tests ---

  @Test
  void testSerializationIncludesTypeField() {
    Dog dog = new Dog("Rex", 10);
    String json = gson.toJson(dog, Animal.class);

    assertTrue(json.contains("\"type\":\"Dog\""));
    assertTrue(json.contains("\"name\":\"Rex\""));
    assertTrue(json.contains("\"barkVolume\":10"));
  }

  @Test
  void testDeserializationCreatesCorrectSubtype() {
    String json = "{\"name\":\"Whiskers\",\"lives\":9,\"type\":\"Cat\"}";
    Animal animal = gson.fromJson(json, Animal.class);

    assertTrue(animal instanceof Cat);
    assertEquals("Whiskers", animal.getName());
    assertEquals(9, ((Cat) animal).lives);
  }

  @Test
  void testThrowsOnUnknownTypeDuringSerialization() {
    class Bird implements Animal {
      public String name = "Kiwi";

      public String getName() {
        return name;
      }
    }
    Bird bird = new Bird();

    assertThrows(JsonParseException.class, () -> gson.toJson(bird, Animal.class));
  }

  @Test
  void testThrowsOnUnknownLabelDuringDeserialization() {
    String json = "{\"name\":\"Ghost\",\"type\":\"UnknownAnimal\"}";
    assertThrows(JsonParseException.class, () -> gson.fromJson(json, Animal.class));
  }

  @Test
  void testThrowsOnMissingTypeFieldDuringDeserialization() {
    String json = "{\"name\":\"NoTypeField\"}";
    assertThrows(JsonParseException.class, () -> gson.fromJson(json, Animal.class));
  }

  @Test
  void testRegisterSubtypeRejectsNulls() {
    assertThrows(
        NullPointerException.class,
        () -> RuntimeTypeAdapterFactory.of(Animal.class, "type").registerSubtype(null, "Dog"));

    assertThrows(
        NullPointerException.class,
        () -> RuntimeTypeAdapterFactory.of(Animal.class, "type").registerSubtype(Dog.class, null));
  }

  @Test
  void testRegisterSubtypeRejectsDuplicates() {
    RuntimeTypeAdapterFactory<Animal> f =
        RuntimeTypeAdapterFactory.of(Animal.class, "type").registerSubtype(Dog.class, "Dog");

    // Duplicate class
    assertThrows(IllegalArgumentException.class, () -> f.registerSubtype(Dog.class, "Dog2"));

    // Duplicate label
    assertThrows(IllegalArgumentException.class, () -> f.registerSubtype(Cat.class, "Dog"));
  }

  @Test
  void testOfRejectsNullArguments() {
    assertThrows(NullPointerException.class, () -> RuntimeTypeAdapterFactory.of(null, "type"));
    assertThrows(
        NullPointerException.class, () -> RuntimeTypeAdapterFactory.of(Animal.class, null));
  }

  @Test
  void testCreateReturnsNullForUnrelatedType() {
    RuntimeTypeAdapterFactory<Animal> factory = RuntimeTypeAdapterFactory.of(Animal.class, "type");
    Gson gson = new Gson();
    TypeAdapter<String> adapter =
        factory.create(gson, new com.google.gson.reflect.TypeToken<String>() {});
    assertNull(adapter);
  }
}
