package nz.ac.wgtn.swen225.lc.recorder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.awt.*;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;
import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.domain.EmptyTile;

interface GameStateMock {
  // Remove once actual gameState has been implemented
}

record MockState(int health, double score, String name, int level) implements GameStateMock {}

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
 * @author Nick Kho 300664178
 */
public class Recorder<T> {

  private ArrayList<GameStateMock> history = new ArrayList<>(); // Update to real game state

  private int cursor;
  private ArrayList<Move> moveHistory = new ArrayList<>();
  private int identifier = 1;
  private TimerMock timer;
  public RuntimeTypeAdapterFactory<Tile> tileAdapter =
      RuntimeTypeAdapterFactory.of(Tile.class, "type")
          .registerSubtype(TreasureTile.class, "TreasureTile")
          .registerSubtype(WallTile.class, "WallTile")
          .registerSubtype(EmptyTile.class, "EmptyTile")
          .registerSubtype(ExitLockTile.class, "ExitLockTile")
          .registerSubtype(InfoTile.class, "InfoTile")
          .registerSubtype(KeyTile.class, "KeyTile")
          .registerSubtype(LockedDoorTile.class, "LockedDoorTile")
          .registerSubtype(ExitTile.class, "ExitTile");

  /**
   * Constructor
   *
   * <p>The recorder object must be initialized with an identifier for the replay and a reference to
   * the timer.
   *
   * @param identifier
   * @param timer
   */
  public Recorder(int identifier, TimerMock timer) {
    this.identifier = identifier;
    this.timer = timer;

    assert timer != null;
  }

  /**
   * Records the state of the maze along with a tick timestamp into the replay.
   *
   * <p>To be called from the App module whenever a move is made to be saved under the replay.
   *
   * @param maze
   * @param tick
   */
  public void recordMove(Maze maze, int tick, Chap chap) {
    moveHistory.add(new Move(chap, maze, tick));
  }

  public Move fetchMove(int tick) {
    // Note: currently for testing, just retrieve the latest move.
    return moveHistory.getLast();
  }

  /**
   * Saves the current history of moves into a replay.
   *
   * <p>To be called from the App module once a level is completed. The replay is saved under the
   * `replay` directory with the recorder's unique identifier.
   */
  public void writeCurrentMoveHistory() {
    Gson gson = new GsonBuilder().registerTypeAdapterFactory(tileAdapter).create();

    // Ensure the directory exists
    File dir = new File("replays");
    if (!dir.exists()) {
      boolean created = dir.mkdirs();
      if (!created) {
        throw new IllegalStateException("Failed to create directory: " + dir.getAbsolutePath());
      }
    }

    try (FileWriter writer = new FileWriter("replays/" + String.valueOf(identifier) + ".json")) {
      gson.toJson(moveHistory, writer);
    } catch (java.io.IOException e) {
      e.printStackTrace();
      throw new IllegalArgumentException("writeCurrentMoveHistory: Error whilst writing to file");
    }

    System.out.println("Successfully written to " + identifier);
  }

  /**
   * Loads a past replay.
   *
   * <p>To be called from the App module to load a past replay into the recorder. Looks under the
   * `replay` directory for the path name.
   *
   * @param path
   */
  public void readJsonHistory(String path) {
    moveHistory.clear();
    Gson gson = new GsonBuilder().registerTypeAdapterFactory(tileAdapter).create();
    try (FileReader reader = new FileReader("replays/" + path)) {
      moveHistory = gson.fromJson(reader, new TypeToken<List<Move>>() {}.getType());
    } catch (java.io.IOException e) {
      throw new IllegalArgumentException("readJsonHistory: error whilst reading from file");
    }
    System.out.println("Successfully read replay from " + path);
  }
}
