package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.io.File;
import java.lang.reflect.Type;
import java.util.List;
import javax.swing.JLabel;
import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.recorder.*;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

public class ReplayState {
  private final AppStateManager manager;
  private AppController controller;
  private final Recorder<Move<ChapData>> recorder;
  private final RendererPanel panel;
  private final JLabel tickLabel;
  private int currentTick = 1;

  /**
   * @param manager
   * @param replayFilePath path to the replay JSON file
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

    panel = new RendererPanel(controller.state());

    controller = new AppController(recorder.getLevel());

    tickLabel = new JLabel("Tick: 0");
    tickLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(40));
    tickLabel.setForeground(Color.WHITE);
    tickLabel.setBounds(AppPanel.SIZE.width - 200, 20, 300, 100);
  }

  /** Plays the next frame of the replay. */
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

  public void playPrevFrame() {
    if (currentTick <= 1) return; // Already at the start

    // Step back one tick
    currentTick--;

    // Reset the controller to the initial state
    controller = new AppController("level1");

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
    tickLabel.repaint(); // force label repaint
    panel.revalidate(); // ensure layout updates
    panel.repaint(); // repaint the whole panel
  }

  /** Check if the replay has reached the end (Chap on ExitTile). */
  private void checkReplayEnd() {
    List<List<Tile>> grid = controller.state().maze().tiles();
    Chap chap = controller.state().getChap();
    Tile chapTile = grid.get(chap.position().y).get(chap.position().x);

    if (chapTile instanceof ExitTile) {
      manager.toMenu();
    }
  }

  public RendererPanel panel() {
    return panel;
  }

  public JLabel tickLabel() {
    return tickLabel;
  }

  public int currentTick() {
    return currentTick;
  }

  public void startAuto() {
    recorder.stop();
    recorder.start((a) -> playNextFrame());
  }

  public void stopAuto() {
    recorder.stop();
  }

  public void startAutoReverse() {
    recorder.stop();
    recorder.start((a) -> playPrevFrame());
  }

  public void increaseSpeed() {
    recorder.speedUp();
  }

  public void decreaseSpeed() {
    recorder.speedDown();
  }
}
