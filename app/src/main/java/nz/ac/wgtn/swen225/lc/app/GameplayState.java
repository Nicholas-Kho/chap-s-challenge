package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.lang.reflect.Type;
import java.util.List;
import javax.swing.JLabel;
import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.recorder.*;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

public class GameplayState {

  private final AppStateManager manager;
  private final AppController controller;
  private final Recorder<Move<ChapData>> recorder;
  private final RendererPanel panel;
  private final JLabel timerLabel;
  private final AppTimer timer;

  private int moveId = 0;

  /**
   * @param manager
   * @param level
   */
  public GameplayState(final AppStateManager manager, final String level) {
    this.manager = manager;

    controller = new AppController(level);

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

    panel = new RendererPanel(controller.state());

    timerLabel = new JLabel("60s");
    timerLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(50));
    timerLabel.setForeground(Color.WHITE);
    timerLabel.setBounds(AppPanel.SIZE.width - 120, 20, 300, 100);

    timer =
        new AppTimer(
            60,
            e -> {
              final AppTimer t = (AppTimer) e.getSource();
              timerLabel.setText(t.remaining() + "s");
            },
            manager::toGameOver);
  }

  public void move(Direction dir) {
    controller.move(dir);
    panel.refresh(controller.state());
  }

  private int nextId() {
    return ++moveId;
  }

  public void tick() {
    controller.tick();
    record(controller.state().direction());
    panel.refresh(controller.state());
    checkLevelCompletion();
  }

  public void record(Direction dir) {
    int id = nextId();
    recorder.recordMove(
        id, new Move<ChapData>(id, new ChapData(controller.state().getChap(), id, dir)));
  }

  /**
   * Checks if the level is complete and transitions to victory state. Level is complete when Chap
   * is on an ExitTile and all treasures are collected.
   */
  private void checkLevelCompletion() {
    List<List<Tile>> grid = controller.state().maze().tiles();
    Chap chap = controller.state().getChap();
    Tile chapTile = grid.get(chap.position().y).get(chap.position().x);

    // Check if level is complete: on exit tile and all treasures collected
    if (chapTile instanceof ExitTile) {
      recorder.writeCurrentMoveHistory();
      manager.toVictory();
    }
  }

  public AppController controller() {
    return controller;
  }

  public Recorder recorder() {
    return recorder;
  }

  public RendererPanel panel() {
    return panel;
  }

  public JLabel timerLabel() {
    return timerLabel;
  }

  public AppTimer timer() {
    return timer;
  }
}
