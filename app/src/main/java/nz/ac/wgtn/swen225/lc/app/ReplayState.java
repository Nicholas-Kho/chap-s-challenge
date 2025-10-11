package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.io.File;
import java.lang.reflect.Type;
import java.util.List;
import javax.swing.JLabel;
import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.recorder.*;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

/**
 * The {@code ReplayState} class manages the replay functionality of the game, allowing users to
 * step through previously recorded gameplay sequences.
 *
 * <p>This class handles loading replay data from a JSON file, managing frame progression forward
 * and backward, updating the renderer to reflect each game state, and controlling playback speed
 * and direction.
 *
 * <p>Responsibilities include:
 *
 * <ul>
 *   <li>Loading recorded moves from disk using {@link Recorder}
 *   <li>Reconstructing game state per frame with {@link AppController}
 *   <li>Rendering visual updates via {@link RendererPanel}
 *   <li>Managing playback controls (forward, reverse, speed, auto play)
 * </ul>
 *
 * @see AppController
 * @see Recorder
 * @see RendererPanel
 * @author Piper Inns Hall
 */
public class ReplayState {

  private final AppStateManager manager;
  private AppController controller;
  private final Recorder<Move<ChapData>> recorder;
  private final RendererPanel panel;
  private final JLabel tickLabel;
  private int currentTick = 1;

  /**
   * Constructs a new {@code ReplayState} that loads a recorded game replay from the given file
   * path.
   *
   * <p>The replay data is deserialized and linked with a {@link Recorder}, which replays game moves
   * recorded during a previous session. The {@link RendererPanel} and tick label are also
   * initialized for visual feedback.
   *
   * @param manager the state manager controlling transitions between app states
   * @param replayFilePath the path to the replay JSON file containing recorded moves
   * @throws IllegalArgumentException if the replay file cannot be loaded or parsed
   * @see Recorder
   * @see RendererPanel
   * @see AppController
   * @author Piper Inns Hall
   */
  public ReplayState(final AppStateManager manager, final String replayFilePath) {
    this.manager = manager;

    // Initialize recorder with type adapters
    RuntimeTypeAdapterFactory<Tile> tileAdapter =
        RuntimeTypeAdapterFactory.of(Tile.class, "type")
            .registerSubtype(TreasureTile.class, "TreasureTile")
            .registerSubtype(WallTile.class, "WallTile")
            .registerSubtype(EmptyTile.class, "EmptyTile")
            .registerSubtype(ExitLockTile.class, "ExitLockTile")
            .registerSubtype(InfoTile.class, "InfoTile")
            .registerSubtype(KeyTile.class, "KeyTile")
            .registerSubtype(LockedDoorTile.class, "LockedDoorTile")
            .registerSubtype(ExitTile.class, "ExitTile");

    SerializationStrategy serializer = new GsonSerializationStrategy(tileAdapter);
    Type moveListType = new com.google.gson.reflect.TypeToken<List<Move<ChapData>>>() {}.getType();
    recorder = new Recorder<>(serializer, moveListType, manager.level());

    // Load replay data
    File replayFile = new File(replayFilePath);
    recorder.readJsonHistory(replayFile.getName());
    controller = new AppController(recorder.getLevel());

    panel = new RendererPanel(controller.state());

    tickLabel = new JLabel("Tick: 0");
    tickLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(40));
    tickLabel.setForeground(Color.WHITE);
    tickLabel.setBounds(AppPanel.SIZE.width - 200, 20, 300, 100);
  }

  /**
   * Plays the next frame of the replay sequence, advancing the replay by one tick.
   *
   * <p>Retrieves the next recorded move, updates the controller's model direction, advances the
   * game state, refreshes the renderer, and updates the tick counter.
   *
   * @see #playPrevFrame()
   * @see #startAuto()
   * @author Piper Inns Hall
   */
  public void playNextFrame() {
    Move<ChapData> move = recorder.fetchMove(currentTick);

    if (move != null) {
      controller.model().setDirection(move.move().direction());
    }

    controller.tick();
    panel.refresh(controller.state());
    tickLabel.setText("Tick: " + currentTick);
    currentTick++;

    checkReplayEnd();
  }

  /**
   * Steps backward one frame in the replay sequence.
   *
   * <p>Reconstructs the game state up to the previous tick by reinitializing the controller and
   * replaying all moves up to the target frame.
   *
   * @see #playNextFrame()
   * @see #startAutoReverse()
   * @author Piper Inns Hall
   */
  public void playPrevFrame() {
    if (currentTick <= 1) return; // Already at the start

    // Step back one tick
    currentTick--;

    // Reset the controller to the initial state
    controller = new AppController(recorder.getLevel());

    // Replay all moves up to the current tick
    for (int tick = 1; tick <= currentTick; tick++) {
      Move<ChapData> move = recorder.fetchMove(tick);
      if (move != null) {
        controller.model().setDirection(move.move().direction());
      }
      controller.tick(); // Advance state for this move
    }

    // Refresh visuals and update tick label
    panel.refresh(controller.state());
    tickLabel.setText("Tick: " + currentTick);
    tickLabel.repaint();
    panel.revalidate();
    panel.repaint();
  }

  /**
   * Checks whether the replay has reached its end state.
   *
   * <p>If the {@link Chap} is currently positioned on an {@link ExitTile}, the replay is considered
   * complete, and the state manager returns the app to the main menu.
   *
   * @see ExitTile
   * @see AppStateManager#toMenu()
   * @author Piper Inns Hall
   */
  private void checkReplayEnd() {
    List<List<Tile>> grid = controller.state().maze().tiles();
    Chap chap = controller.state().getChap();
    Tile chapTile = grid.get(chap.position().y).get(chap.position().x);

    if (chapTile instanceof ExitTile) {
      recorder.stop();
      manager.toMenu();
    }
    if (recorder.lastMoveMade()) {
      System.out.println("Last move made");
      recorder.stop();
      manager.toMenu();
    }
  }

  /**
   * Returns the {@link RendererPanel} responsible for drawing the replay.
   *
   * @return the active renderer panel displaying the replay state
   * @see RendererPanel
   * @author Piper Inns Hall
   */
  public RendererPanel panel() {
    return panel;
  }

  /**
   * Returns the Swing label used to display the current tick number.
   *
   * @return the tick label component
   * @see JLabel
   * @author Piper Inns Hall
   */
  public JLabel tickLabel() {
    return tickLabel;
  }

  /**
   * Returns the current replay tick index.
   *
   * @return the current tick number
   * @author Piper Inns Hall
   */
  public int currentTick() {
    return currentTick;
  }

  /**
   * Starts automatic replay playback in forward direction.
   *
   * <p>The recorder begins invoking {@link #playNextFrame()} at regular intervals.
   *
   * @see #stopAuto()
   * @see #startAutoReverse()
   * @author Piper Inns Hall
   */
  public void startAuto() {
    recorder.stop();
    recorder.start((a) -> playNextFrame());
  }

  /**
   * Stops automatic replay playback if it is currently running.
   *
   * @see #startAuto()
   * @see #startAutoReverse()
   * @author Piper Inns Hall
   */
  public void stopAuto() {
    recorder.stop();
  }

  /**
   * Starts automatic replay playback in reverse order.
   *
   * <p>The recorder repeatedly invokes {@link #playPrevFrame()} to step backwards through the
   * replay sequence.
   *
   * @see #startAuto()
   * @see #stopAuto()
   * @author Piper Inns Hall
   */
  public void startAutoReverse() {
    recorder.stop();
    recorder.start((a) -> playPrevFrame());
  }

  /**
   * Increases the speed of automatic replay playback.
   *
   * <p>This method delegates to the {@link Recorder#speedUp()} method.
   *
   * @see Recorder#speedUp()
   * @author Piper Inns Hall
   */
  public void increaseSpeed() {
    recorder.speedUp();
  }

  /**
   * Decreases the speed of automatic replay playback.
   *
   * <p>This method delegates to the {@link Recorder#speedDown()} method.
   *
   * @see Recorder#speedDown()
   * @author Piper Inns Hall
   */
  public void decreaseSpeed() {
    recorder.speedDown();
  }
}
