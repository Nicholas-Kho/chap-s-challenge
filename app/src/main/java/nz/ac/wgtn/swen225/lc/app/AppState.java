package nz.ac.wgtn.swen225.lc.app;

/**
 * Functional interface representing a state of the application.
 *
 * <p>Each state provides an {@link #enter()} method that sets up the state and returns a cleanup
 * Runnable to undo the state when switching away.
 *
 * @author Piper Inns Hall
 */
@FunctionalInterface
public interface AppState {
  /**
   * Enters this state.
   *
   * @return a Runnable to clean up this state when exiting
   */
  Runnable enter(AppStateManager manager); // Return cleanup Runnable
}
