package nz.ac.wgtn.swen225.lc.app;

import java.awt.event.KeyEvent;
import java.util.HashMap;
import java.util.Map;
import javax.swing.SwingUtilities;
import nz.ac.wgtn.swen225.lc.domain.Direction;

/**
 * Manages the current state of the application and handles transitions between different
 * application screens (menu, game, pause, etc.).
 *
 * <p>Responsibilities include running setup and cleanup logic for states, storing current game data
 * (level, game state, replay file), and providing key bindings for movement.
 *
 * @see AppPanel
 * @see AppStates
 * @see Direction
 * @author Piper Inns Hall
 */
public class AppStateManager {

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** The panel that owns this state manager. */
  private final AppPanel panel;

  /** The current level being played. */
  private String level;

  /** The current gameplay state. */
  private GameplayState state;

  /** The file path for replaying a recorded game. */
  private String replayFilePath;

  /** Map of movement keys corresponding to directions. */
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
   * Constructs an {@code AppStateManager} for the given panel.
   *
   * @param panel the {@link AppPanel} that owns this state manager
   * @see AppPanel
   * @author Piper Inns Hall
   */
  public AppStateManager(AppPanel panel) {
    this.panel = panel;
  }

  /**
   * Cleans up the current state and transitions to a new state.
   *
   * <p>Executes the {@code cleanup} logic of the current state, then calls the {@code enter} method
   * of the new {@link AppStates} to set it up, and stores the new state's cleanup logic for later.
   *
   * @param s the {@link AppStates} to change to
   * @see AppStates
   * @author Piper Inns Hall
   */
  private void changeState(final AppStates s) {
    assert SwingUtilities.isEventDispatchThread();
    assert s != null : "s cannot be null";
    cleanup.run(); // Cleanup previous state
    cleanup = s.state.enter(this); // Setup new state
  }

  /**
   * Executes arbitrary setup code and returns a cleanup {@link Runnable}.
   *
   * <p>The {@code start} Runnable is executed immediately to initialize the state, and {@code stop}
   * is returned to be called later when cleaning up.
   *
   * @param start code to run immediately when entering the state
   * @param stop code to run when cleaning up the state
   * @return a {@link Runnable} representing the cleanup logic for this state
   * @see Runnable
   * @author Piper Inns Hall
   */
  public Runnable enter(final Runnable start, final Runnable stop) {
    assert start != null : "Start Runnable cannot be null";
    assert stop != null : "Stop Runnable cannot be null";
    start.run(); // Run state setup logic immediately
    panel.revalidate();
    panel.repaint();
    return stop; // Store cleanup logic
  }

  /** Returns the {@link AppPanel} that owns this state manager. */
  public AppPanel panel() {
    return panel;
  }

  /** Returns the current level. */
  public String level() {
    return level;
  }

  /** Sets the current level. */
  public void level(String level) {
    this.level = level;
  }

  /** Returns the current gameplay state. */
  public GameplayState state() {
    return state;
  }

  /** Sets the current gameplay state. */
  public void state(GameplayState state) {
    this.state = state;
  }

  /** Returns the file path for replaying a recorded game. */
  public String replayFilePath() {
    return replayFilePath;
  }

  /** Sets the file path for replaying a recorded game. */
  public void replayFilePath(String path) {
    this.replayFilePath = path;
  }

  /** Returns the movement key mapping. */
  public Map<Direction, Integer> movementKeys() {
    return movementKeys;
  }

  /** Switches to the main menu state. */
  public void toMenu() {
    changeState(AppStates.MENU);
  }

  /** Switches to the gameplay state for the specified level. */
  public void toLevel(String level) {
    cleanup.run();
    this.level = level;
    changeState(AppStates.GAME);
  }

  /** Switches to the pause menu state. */
  public void toPause() {
    changeState(AppStates.PAUSE);
  }

  /** Switches to the options menu state. */
  public void toOptions() {
    changeState(AppStates.OPTIONS);
  }

  /** Switches to the load screen state. */
  public void toLoad() {
    changeState(AppStates.LOAD);
  }

  /** Switches to the extras screen state. */
  public void toExtras() {
    changeState(AppStates.EXTRAS);
  }

  /** Switches to the replay screen state. */
  public void toReplay() {
    changeState(AppStates.REPLAY);
  }

  /** Switches to the about screen state. */
  public void toAbout() {
    changeState(AppStates.ABOUT);
  }

  /** Switches to the help screen state. */
  public void toHelp() {
    changeState(AppStates.HELP);
  }

  /** Switches to the victory screen state. */
  public void toVictory() {
    changeState(AppStates.VICTORY);
  }

  /** Switches to the game over screen state. */
  public void toGameOver() {
    changeState(AppStates.GAME_OVER);
  }
}
