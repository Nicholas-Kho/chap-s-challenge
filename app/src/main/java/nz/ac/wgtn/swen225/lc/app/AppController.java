package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;

/**
 * The {@code AppController} class manages the game's logic and progression by coordinating a {@link
 * GameModel} and the current {@link GameState}.
 *
 * <p>Responsibilities include handling directional movement, ticking the game state forward, and
 * supporting instant moves that occur once per tick.
 *
 * @see GameModel
 * @see GameState
 * @see Direction
 * @see GsonMazeLoader
 * @author Piper Inns Hall
 */
public class AppController {

  private final GameModel model;
  private GameState state;

  /** Tracks whether an instant move has been used during the current tick. */
  private boolean instantUsedThisTick = false;

  /**
   * Constructs an {@code AppController} for the specified level.
   *
   * <p>Loads the level using {@link GsonMazeLoader}, initializes the game state, and creates a new
   * {@link GameModel} for gameplay.
   *
   * @param level the name of the level to load
   * @see GsonMazeLoader
   * @see GameModel
   * @author Piper Inns Hall
   */
  public AppController(final String level) {
    var load = GsonMazeLoader.loadLevel(level);
    state = load.g();
    model = new GameModel();
  }

  /**
   * Constructs an {@code AppController} from a previously saved {@link GameState}.
   *
   * <p>This allows resuming a game from a specific state. The model's direction is set to match the
   * loaded state.
   *
   * @param loadedState the previously saved {@link GameState} to load
   * @see GameModel
   * @see GameState
   * @author Piper Inns Hall
   */
  public AppController(GameState loadedState) {
    this.state = loadedState;
    this.model = new GameModel();
    this.model.setDirection(loadedState.direction());
  }

  /**
   * Applies a directional move to the game.
   *
   * <p>If the move differs from the current state direction and no instant move has been used this
   * tick, it applies an instant move and updates the game state.
   *
   * @param dir the {@link Direction} to apply
   * @see Direction
   * @see GameModel#instant(boolean)
   * @see GameModel#nextState(GameState, boolean)
   * @author Piper Inns Hall
   */
  public void move(Direction dir) {
    model.setDirection(dir);

    if (!instantUsedThisTick && dir != state.direction() && dir != Direction.NONE) {
      model.instant(true);
      state = model.nextState(state, false);
      instantUsedThisTick = true;
    }
  }

  /**
   * Advances the game state by one tick.
   *
   * <p>This updates the {@link GameState} using the {@link GameModel}, resets the instant move
   * flag, and clears the model direction if an instant move was used.
   *
   * @see GameModel#nextState(GameState, boolean)
   * @see GameModel#instant(boolean)
   * @see Direction#NONE
   * @author Piper Inns Hall
   */
  public void tick() {
    state = model.nextState(state, true);
    model.instant(false);
    if (instantUsedThisTick) {
      model.setDirection(Direction.NONE);
    }
    instantUsedThisTick = false;
  }

  /**
   * Returns the {@link GameModel} used by this controller.
   *
   * @return the active {@link GameModel}
   * @see GameModel
   * @author Piper Inns Hall
   */
  public GameModel model() {
    return model;
  }

  /**
   * Returns the current {@link GameState}.
   *
   * @return the current {@link GameState}
   * @see GameState
   * @author Piper Inns Hall
   */
  public GameState state() {
    return state;
  }
}
