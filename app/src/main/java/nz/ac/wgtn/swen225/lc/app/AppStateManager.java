package nz.ac.wgtn.swen225.lc.app;

import javax.swing.SwingUtilities;

class AppStateManager {

  /** Runnable used to clean up the previous state when switching states. */
  private Runnable cleanup = () -> {};

  /** The panel that owns the state instance */
  private AppPanel panel;

  AppStateManager(AppPanel panel) {
    this.panel = panel;
  }

  /**
   * Cleans up the previous state and changes to a new state.
   *
   * <p>This method runs the {@code cleanup} Runnable to clean up the current active {@link
   * AppState}, then calls the {@code enter} method of the {@link AppState} interface to set up the
   * new state and sets the {@code cleanup} Runnable to be the clean up of the new {@link AppState}
   *
   * @param s the state to change to
   */
  public void change(final AppStates s) {
    assert SwingUtilities.isEventDispatchThread();
    assert s != null : "s cannot be null";
    cleanup.run(); // Cleanup previous state
    cleanup = s.state.enter(panel); // Setup new state
  }

  /**
   * Runs arbitrary setup code and returns a cleanup Runnable.
   *
   * <p>This method runs the {@code start} Runnable immediately, then stores {@code stop} as the
   * cleanup logic for later.
   *
   * @param start code to run immediately when entering the state
   * @param stop code to run when cleaning up the state
   * @return a Runnable representing the cleanup logic
   */
  public Runnable enter(final Runnable start, final Runnable stop) {
    assert start != null : "Start Runnable cannot be null";
    assert stop != null : "Stop Runnable cannot be null";
    start.run(); // Run state setup logic immediately
    panel.revalidate();
    panel.repaint();
    return stop; // Store cleanup logic
  }
}
