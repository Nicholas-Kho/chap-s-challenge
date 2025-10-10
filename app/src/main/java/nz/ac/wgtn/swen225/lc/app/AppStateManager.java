package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.SwingUtilities;
import nz.ac.wgtn.swen225.lc.domain.Direction;

/**
 * Manages the current state of the application, providing methods to transition between states and
 * handling setup and cleanup logic for each state.
 */
public class AppStateManager {

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** The panel that owns the state instance. */
  private final AppPanel panel;

  /** The current level */
  private String level;

  /** The game state */
  private GameplayState state;

  /** The file to replay in the recorder */
  private String replayFilePath;

  /** Map of custom key bindings for movement */
  private final Map<Direction, Integer> movementKeys =
      new HashMap<>() {
        {
          put(Direction.UP, KeyEvent.VK_UP);
          put(Direction.DOWN, KeyEvent.VK_DOWN);
          put(Direction.LEFT, KeyEvent.VK_LEFT);
          put(Direction.RIGHT, KeyEvent.VK_RIGHT);
        }
      };

  /**
   * Constructs an AppStateManager for the given panel.
   *
   * @param panel the {@link AppPanel} that owns this state manager
   */
  public AppStateManager(AppPanel panel) {
    this.panel = panel;
  }

  /**
   * Cleans up the previous state and changes to a new state.
   *
   * <p>This method runs the {@code cleanup} Runnable to clean up the current active {@link
   * AppState}, then calls the {@code enter} method of the {@link AppState} interface to set up the
   * new state, and sets the {@code cleanup} Runnable to the cleanup of the new {@link AppState}.
   *
   * @param s the {@link AppStates} to change to
   */
  private void changeState(final AppStates s) {
    assert SwingUtilities.isEventDispatchThread();
    assert s != null : "s cannot be null";
    cleanup.run(); // Cleanup previous state
    cleanup = s.state.enter(this); // Setup new state
  }

  /**
   * Runs arbitrary setup code and returns a cleanup {@link Runnable}.
   *
   * <p>This method executes the {@code start} Runnable immediately to set up the state, then stores
   * {@code stop} as the cleanup logic for later.
   *
   * @param start code to run immediately when entering the state
   * @param stop code to run when cleaning up the state
   * @return a {@link Runnable} representing the cleanup logic for this state
   */
  public Runnable enter(final Runnable start, final Runnable stop) {
    assert start != null : "Start Runnable cannot be null";
    assert stop != null : "Stop Runnable cannot be null";
    start.run(); // Run state setup logic immediately
    panel.revalidate();
    panel.repaint();
    return stop; // Store cleanup logic
  }

  /** Return the panel that owns the state instance */
  public AppPanel panel() {
    return panel;
  }

  /** Return the current level */
  public String level() {
    return level;
  }

  /** Set the current level */
  public void level(String level) {
    this.level = level;
  }

  /** Return the game model */
  public GameplayState state() {
    return state;
  }

  /** Set the game state */
  public void state(GameplayState state) {
    this.state = state;
  }

  /** Return the file to replay */
  public String replayFilePath() {
    return replayFilePath;
  }

  /** Set the file to replay */
  public void replayFilePath(String path) {
    this.replayFilePath = path;
  }

  /** Return the movement key map */
  public Map<Direction, Integer> movementKeys() {
    return movementKeys;
  }

  /**
   * Switches the app state to the main menu.
   *
   * @see AppStates#MENU
   */
  public void toMenu() {
    changeState(AppStates.MENU);
  }

  /**
   * Switches the app state to the game.
   *
   * @see AppStates#GAME
   */
  public void toLevel(String level) {
    cleanup.run();
    this.level = level;
    changeState(AppStates.GAME);
  }

  /**
   * Switches the app state to the pause menu.
   *
   * @see AppStates#PAUSE
   */
  public void toPause() {
    changeState(AppStates.PAUSE);
  }

  /**
   * Switches the app state to the options menu.
   *
   * @see AppStates#OPTIONS
   */
  public void toOptions() {
    changeState(AppStates.OPTIONS);
  }

  /**
   * Switches the app state to the load screen.
   *
   * @see AppStates#LOAD
   */
  public void toLoad() {
    changeState(AppStates.LOAD);
  }

  /**
   * Switches the app state to the extras screen.
   *
   * @see AppStates#EXTRAS
   */
  public void toExtras() {
    changeState(AppStates.EXTRAS);
  }

  /**
   * Switches the app state to the replay screen.
   *
   * @see AppStates#REPLAY
   */
  public void toReplay() {
    changeState(AppStates.REPLAY);
  }

  /**
   * Switches the app state to the about screen.
   *
   * @see AppStates#ABOUT
   */
  public void toAbout() {
    changeState(AppStates.ABOUT);
  }

  /**
   * Switches the app state to the help screen.
   *
   * @see AppStates#HELP
   */
  public void toHelp() {
    changeState(AppStates.HELP);
  }

  /**
   * Switches the app state to the victory screen.
   *
   * @see AppStates#VICTORY
   */
  public void toVictory() {
    changeState(AppStates.VICTORY);
  }

  /**
   * Switches the app state to the game over screen.
   *
   * @see AppStates#GAME_OVER
   */
  public void toGameOver() {
    changeState(AppStates.GAME_OVER);
  }
}
