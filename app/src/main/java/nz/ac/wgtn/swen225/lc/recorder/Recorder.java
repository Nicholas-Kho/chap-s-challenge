package nz.ac.wgtn.swen225.lc.recorder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

interface GameStateMock {
  // Remove once actual gameState has been implemented
}

record MockState(int health, double score, String name, int level) implements GameStateMock {}

public class Recorder {
  private ArrayList<GameStateMock> history = new ArrayList<>(); // Update to real game state
  int identifier;
  int cursor;

  public void runTestMethods() {
    history.add(new MockState(10, 150.7, "Chip", 3));
    history.add(new MockState(20, 79.3, "Chap", 1));
    System.out.println("Running test method.");
    storeJsonHistory(history, "history.json");
    history.clear();
    for (GameStateMock g : history) {
      System.out.println(g);
    }
    System.out.println("Printing history");
    loadJsonHistory("history.json");
    for (GameStateMock g : history) {
      System.out.println(g);
    }
  }

  /**
   * Store a gameState into the history.
   *
   * @param gameState
   */
  public void record(GameStateMock gameState) {
    throw new IllegalArgumentException("to be implemented");
  }

  /**
   * Store the history of a gameState into a json file.
   *
   * @return
   */
  public boolean storeJsonHistory(ArrayList<GameStateMock> gameStateHistory, String fileName) {

    Gson gson = new GsonBuilder().setPrettyPrinting().create();

    try (FileWriter writer = new FileWriter(fileName)) {
      gson.toJson(gameStateHistory, writer);
    } catch (java.io.IOException e) {
      e.printStackTrace();
      assert false : "Error whilst writing to file " + fileName;
    }

    return true;
  }

  /** Load a history of gameStates from a json file. */
  public boolean loadJsonHistory(String path) {
    Gson gson = new Gson();
    try (FileReader reader = new FileReader(path)) {
      history = gson.fromJson(reader, new TypeToken<List<MockState>>() {}.getType());

    } catch (java.io.IOException e) {
      assert false : "Error whilst reading from file " + path;
    }
    return true;
  }

  /**
   * Return the previous gameState from history.
   *
   * @return
   */
  public GameStateMock redo() {
    throw new IllegalArgumentException("to be implemented");
  }

  public boolean clearHistory() {
    throw new IllegalArgumentException("to be implemented");
  }
}
