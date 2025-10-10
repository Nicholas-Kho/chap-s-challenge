package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;

public class AppController {

  private final GameModel model;
  private GameState state;

  /** Track if an instant move has been used in this tick */
  private boolean instantUsedThisTick = false;

  public AppController(final String level) {
    var load = GsonMazeLoader.loadLevel(level);
    state = load.g();
    model = new GameModel();
  }

  /** Constructor for loading a saved game state */
  public AppController(GameState loadedState) {
    this.state = loadedState;
    this.model = new GameModel();
    // Set the model's direction to match the loaded state
    this.model.setDirection(loadedState.direction());
  }

  public void move(Direction dir) {
    model.setDirection(dir);

    // Only allow one instant move per tick
    if (!instantUsedThisTick && dir != state.direction() && dir != Direction.NONE) {
      model.instant(true);
      state = model.nextState(state, false);
      instantUsedThisTick = true;
    }
  }

  public void tick() {
    state = model.nextState(state, true);
    model.instant(false);
    if (instantUsedThisTick) {
      model.setDirection(Direction.NONE);
    }
    instantUsedThisTick = false;
  }

  public GameModel model() {
    return model;
  }

  public GameState state() {
    return state;
  }
}
