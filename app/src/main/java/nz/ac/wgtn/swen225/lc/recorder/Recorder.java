package nz.ac.wgtn.swen225.lc.recorder;


import java.util.ArrayList;
import java.util.List;

interface GameStateMock {
  // Remove once actual gameState has been implemented
}
public class Recorder {
  private ArrayList<GameStateMock> history = new ArrayList<>(); // Update to real game state
  int identifier;
  int cursor;

  /**
   * Store a gameState into the history.
   * @param gameState
   */
  public void record(GameStateMock gameState) {
    throw new IllegalArgumentException("to be implemented");
  }

  /**
   * Store the history of a gameState into a json file.
   * @return
   */
  public boolean storeJsonHistory(GameStateMock gameState) {
    throw new IllegalArgumentException("to be implemented");
  }

  /**
   * Load a history of gameStates from a json file.
   */
  public void loadJsonHistory() {
    throw new IllegalArgumentException("to be implemented");
  }

  /**
   * Return the previous gameState from history.
   * @return
   */
  public GameStateMock redo() {
    throw new IllegalArgumentException("to be implemented");
  }

  public boolean clearHistory(){
    throw new IllegalArgumentException("to be implemented");
  }
}
