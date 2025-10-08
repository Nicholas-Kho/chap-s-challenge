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
  private final AppController controller;
  private final Recorder<Move<ChapData>> recorder;
  private final RendererPanel panel;
  private final JLabel tickLabel;
  private int currentTick = 1;

  /**
   * @param manager
   * @param replayFilePath path to the replay JSON file
   */
  public ReplayState(
      final AppStateManager manager, final String replayFilePath, final String level) {
    this.manager = manager;
    controller = new AppController("level1");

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
    recorder = new Recorder<>(1, new TimerMock(), serializer, moveListType);

    // Load replay data
    File replayFile = new File(replayFilePath);
    recorder.readJsonHistory(replayFile.getName());

    panel = new RendererPanel(controller.state());
    tickLabel = new JLabel("Tick: 0");
    tickLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(40));
    tickLabel.setForeground(Color.WHITE);
    tickLabel.setBounds(20, 20, 300, 100);
  }

  public void playNextFrame() {
    Move<ChapData> move = recorder.fetchMove(currentTick);

    System.out.println(move);
    System.out.println(currentTick);

    if (move != null) {
      Direction dir = move.move().direction();
      controller.model().setDirection(dir);
    }

    controller.tick();
    panel.refresh(controller.state());
    tickLabel.setText("Tick: " + currentTick);
    currentTick++;

    checkReplayEnd();
  }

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
}
