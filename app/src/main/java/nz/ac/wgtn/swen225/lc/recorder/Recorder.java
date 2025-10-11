package nz.ac.wgtn.swen225.lc.recorder;

import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;
import javax.swing.*;
import nz.ac.wgtn.swen225.lc.renderer.Observer;

/**
 * Recorder class that allows for storing and loading gameStates.
 *
 * <p>Must be initialized with a reference to the timer as well as a unique identifier once
 * completed. This allows for the recorder to control the playback speed of replays. The unique
 * identifier is what the replay will be saved under.
 *
 * <p>Moves are able to stored via recordMove(Maze maze, int tick) with a tick number to timestamp
 * when it was made. Uses a tuple class, Move, to store the Maze with the timestamps.
 *
 * <p>Once the game is complete, the moves are able to be stored via writeCurrentMoveHistory().
 * Replays are saved under the `replay` directory.
 *
 * <p>Moves are able to be retrieved from saved replays via readJsonHistory(String path). The path
 * starts from the `replay` directory, so only the replay identifier needs to be inputted to be
 * retrieved.
 *
 * @param <T> the type parameter
 * @author Nick Kho 300664178
 */
public class Recorder<T extends Move> {

  private final List<T> moveHistory = new ArrayList<>();
  private final HashMap<Integer, T> moveMap = new HashMap<Integer, T>();
  private final int identifier;
  private Timer timer;
  private final int tickDelay = 130;
  private int currentTick;
  private final SerializationStrategy serializer;
  private final Type listType;
  private Observer<Integer> onUpdate;
  private final List<Double> speedValues = List.of(0.33, 0.66, 1.0, 1.33, 1.66, 2.0);
  private int speedValueIndex = 1;
  private String level;
  private final Type moveType;
  private int maxTick = Integer.MIN_VALUE;

  /**
   * Constructor for Recorder
   *
   * <p>The recorder object must be initialized with an identifier for the replay and a reference to
   * the timer.
   *
   * @param serializer the serializer
   * @param listType the list type
   */
  public Recorder(SerializationStrategy serializer, Type listType, String level) {
    this.identifier = generateIdentifier();
    this.serializer = serializer;
    this.listType = listType;
    this.currentTick = 0;
    this.level = level;
    this.timer = new Timer(tickDelay, a -> tick());
    this.moveType = ((ParameterizedType) listType).getActualTypeArguments()[0];
  }

  /**
   * Recorder constructor for loading an existing replay. Used for games halfway completed (saved
   * and loaded).
   *
   * @param serializer
   * @param listType
   * @param identifier
   */
  public Recorder(SerializationStrategy serializer, Type listType, int identifier, String level) {
    this.identifier = identifier;
    readJsonHistory(identifier + ".json");
    this.serializer = serializer;
    this.listType = listType;
    this.currentTick = 0;
    this.level = level;
    this.timer = new Timer(tickDelay, a -> tick());
    this.moveType = ((ParameterizedType) listType).getActualTypeArguments()[0];
  }

  /**
   * Retrieve the Level of the recorder.
   *
   * @return
   */
  public String getLevel() {
    return level;
  }

  /** Calls the observer when the timer has ticked. */
  public void tick() {
    currentTick++;
    onUpdate.update(currentTick);
  }

  /**
   * Check if the current tick is equal or greater than the highest tick move made during the
   * replay.
   *
   * @return
   */
  public boolean lastMoveMade() {
    return currentTick >= maxTick;
  }

  /**
   * Start the timer. Takes in an observer that takes in an integer. The observer will be updated
   * whenever the timer has ticked.
   *
   * @param onUpdate the on update
   */
  public void start(Observer<Integer> onUpdate) {
    this.onUpdate = onUpdate;
    timer.start();
  }

  /** Stop the Swing Recorder timer. */
  public void stop() {
    timer.stop();
  }

  /**
   * Increment the recorder speed timer. Uses the speedValues list to pick a new speed. If the speed
   * index exceeds the speedValues list, it will not change.
   */
  public void updateTimerSpeed() {
    double multiplier = speedValues.get(speedValueIndex);
    int newDelay = (int) Math.max(1, tickDelay / multiplier);
    timer.setDelay(newDelay);
    timer.setInitialDelay(newDelay);
  }

  /** Increase the speed of the recorder timer. */
  public void speedUp() {
    if (speedValueIndex < speedValues.size() - 1) {
      speedValueIndex++;
      updateTimerSpeed();
    }
  }

  /** Decrease the speed of the Recorder timer. */
  public void speedDown() {
    if (speedValueIndex > 0) {
      speedValueIndex--;
      updateTimerSpeed();
    }
  }

  /**
   * Fetch the Swing Recorder timer.
   *
   * @return timer
   */
  public Timer timer() {
    return timer;
  }

  /**
   * Retrieve the list of speed values.
   *
   * @return speed values
   */
  public List<Double> getSpeedValues() {
    return speedValues;
  }

  /**
   * Get the current speed index.
   *
   * @return speed index
   */
  public Integer getSpeedIndex() {
    return speedValueIndex;
  }

  /**
   * Checks identifier.txt for the next unique identifier that may be used. If the file does not
   * exist, create it and start at 1.
   *
   * <p>Used in the constructor to generate a unique identifier for this recorder. The filename will
   * be saved under this identifier.
   *
   * @return
   */
  private int generateIdentifier() {
    File file = new File("identifier.txt");
    int number = 0;

    try {
      if (!file.exists()) {
        file.createNewFile();
        try (FileWriter writer = new FileWriter(file)) {
          writer.write(1);
        }
      }
      try (Scanner scanner = new Scanner(file)) {
        if (scanner.hasNextInt()) {
          number = scanner.nextInt();
        }
      }
      number++;
      try (FileWriter writer = new FileWriter(file, false)) {
        writer.write(Integer.toString(number));
      }
    } catch (IOException e) {
      throw new IllegalArgumentException("Error while getting identifier");
    }
    System.out.println("Identifier " + number + " chosen");
    return number;
  }

  /**
   * Records the state of the maze along with a tick timestamp into the replay.
   *
   * <p>To be called from the App module whenever a move is made to be saved under the replay.
   *
   * @param tick the tick
   * @param move the move
   */
  public void recordMove(int tick, T move) {
    moveHistory.add(move);
    moveMap.put(tick, move);
  }

  /**
   * Given a tick, fetch the corresponding move.
   *
   * @param tick the tick
   * @return t
   */
  public T fetchMove(int tick) {
    return moveMap.get(tick);
  }

  /**
   * Getter for the recorder's identifier.
   *
   * @return int
   */
  public int identifier() {
    return identifier;
  }

  private static class ReplayData<T> {
    String level;
    List<T> moves;

    ReplayData(String level, List<T> moves) {
      this.level = level;
      this.moves = moves;
    }

    public String level() {
      return level;
    }

    public List<T> moves() {
      return moves;
    }
  }

  /**
   * Saves the current history of moves into a replay.
   *
   * <p>To be called from the App module once a level is completed. The replay is saved under the
   * `replay` directory with the recorder's unique identifier.
   */
  public void writeCurrentMoveHistory() {
    File dir = new File("replays");
    if (!dir.exists() && !dir.mkdirs()) {
      throw new IllegalStateException("Failed to create directory: " + dir.getAbsolutePath());
    }

    try (Writer writer = new FileWriter("replays/" + identifier + ".json")) {
      ReplayData<T> data = new ReplayData<>(level, moveHistory);
      Type replayDataType = TypeToken.getParameterized(ReplayData.class, moveType).getType();
      serializer.toJson(data, writer, replayDataType);
    } catch (IOException e) {
      throw new IllegalArgumentException(
          "writeCurrentMoveHistory: Error whilst writing to file", e);
    }

    System.out.println("Successfully written replay " + identifier + " for level " + level);
  }

  /**
   * Loads a past replay.
   *
   * <p>To be called from the App module to load a past replay into the recorder. Looks under the
   * `replay` directory for the path name.
   *
   * @param path the path
   */
  @SuppressWarnings("unchecked")
  public void readJsonHistory(String path) {
    moveHistory.clear();
    int maxTick = 0;
    try (Reader reader = new FileReader("replays/" + path)) {
      Type replayDataType = TypeToken.getParameterized(ReplayData.class, moveType).getType();
      ReplayData<T> data = serializer.fromJson(reader, replayDataType);
      if (data != null && data.moves != null) {
        this.level = data.level;
        moveHistory.addAll(data.moves);
        for (T move : data.moves) {
          moveMap.put(move.tick(), move);
          if (move.tick() > maxTick) {
            maxTick = move.tick(); // keep track of the largest tick
          }
        }
      }
    } catch (IOException e) {
      throw new IllegalArgumentException("readJsonHistory: error whilst reading from file", e);
    }

    System.out.println("Successfully read replay " + path + " for level " + level);
    this.maxTick = maxTick;
  }
}
