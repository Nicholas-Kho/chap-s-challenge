package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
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

  private final JLabel treasuresCollectedLabel;
  private final JLabel treasuresLeftLabel;

  private int moveId = 0;

  public GameplayState(final AppStateManager manager, final String level) {
    this.manager = manager;

    controller = new AppController(level);

    // Recorder setup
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
    java.lang.reflect.Type moveListType =
        new com.google.gson.reflect.TypeToken<List<Move<ChapData>>>() {}.getType();

    recorder = new Recorder<>(serializer, moveListType, level);

    // Panel
    panel = new RendererPanel(controller.state());

    // Timer label
    timerLabel = new JLabel("120s");
    timerLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(50));
    timerLabel.setForeground(Color.WHITE);
    timerLabel.setBounds(20, 0, 200, 50);

    // Treasures labels
    treasuresCollectedLabel = new JLabel("Treasures Collected: 0");
    treasuresCollectedLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(25));
    treasuresCollectedLabel.setForeground(Color.WHITE);
    treasuresCollectedLabel.setBounds(20, 50, 200, 30);

    ExitLockTile exitLock =
        controller.state().maze().tiles().stream()
            .flatMap(List::stream)
            .filter(t -> t instanceof ExitLockTile)
            .map(t -> (ExitLockTile) t)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No ExitLockTile found"));

    treasuresLeftLabel = new JLabel("Treasures Left: " + exitLock.treasureAmount());
    treasuresLeftLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(25));
    treasuresLeftLabel.setForeground(Color.WHITE);
    treasuresLeftLabel.setBounds(20, 80, 200, 30);

    // Timer
    timer =
        new AppTimer(
            120,
            e -> timerLabel.setText(((AppTimer) e.getSource()).remaining() + "s"),
            manager::toGameOver);
  }

  /** Constructor for loading a saved game */
  public GameplayState(
      final AppStateManager manager, GameState loadedState, int timeRemaining, String levelId) {
    this.manager = manager;

    // Use the loaded state instead of creating a new one
    controller = new AppController(loadedState);

    // Recorder setup (same as before)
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
    java.lang.reflect.Type moveListType =
        new com.google.gson.reflect.TypeToken<List<Move<ChapData>>>() {}.getType();

    recorder = new Recorder<>(serializer, moveListType, manager.level());

    // Panel
    panel = new RendererPanel(controller.state());

    // Timer label
    timerLabel = new JLabel(timeRemaining + "s");
    timerLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(50));
    timerLabel.setForeground(Color.WHITE);
    timerLabel.setBounds(20, 0, 200, 50);

    // Treasures labels
    treasuresCollectedLabel = new JLabel("Collected: " + loadedState.treasures());
    treasuresCollectedLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(25));
    treasuresCollectedLabel.setForeground(Color.WHITE);
    treasuresCollectedLabel.setBounds(20, 50, 200, 30);

    ExitLockTile exitLock =
        loadedState.maze().tiles().stream()
            .flatMap(List::stream)
            .filter(t -> t instanceof ExitLockTile)
            .map(t -> (ExitLockTile) t)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No ExitLockTile found"));

    treasuresLeftLabel =
        new JLabel("Left: " + (exitLock.treasureAmount() - loadedState.treasures()));
    treasuresLeftLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(25));
    treasuresLeftLabel.setForeground(Color.WHITE);
    treasuresLeftLabel.setBounds(20, 80, 200, 30);

    // Timer with loaded time
    timer =
        new AppTimer(
            timeRemaining,
            e -> timerLabel.setText(((AppTimer) e.getSource()).remaining() + "s"),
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

    // Update treasures collected
    treasuresCollectedLabel.setText("Collected: " + controller.state().treasures());

    // Update treasures left
    int treasuresAmount =
        controller.state().maze().tiles().stream()
            .flatMap(List::stream)
            .filter(t -> t instanceof ExitLockTile)
            .map(t -> (ExitLockTile) t)
            .findFirst()
            .map(ExitLockTile::treasureAmount)
            .orElse(0);
    treasuresLeftLabel.setText("Left: " + (treasuresAmount - controller.state().treasures()));

    checkLevelState();
  }

  public void record(Direction dir) {
    int id = nextId();
    recorder.recordMove(id, new Move<>(id, new ChapData(controller.state().getChap(), id, dir)));
  }

  private void checkLevelState() {
    GameState state = controller.state();
    List<List<Tile>> grid = state.maze().tiles();
    Chap chap = state.getChap();
    Tile chapTile = grid.get(chap.position().y).get(chap.position().x);

    if (controller.model().chapCollided(state)) {
      recorder.writeCurrentMoveHistory();
      manager.toGameOver();
    }

    if (chapTile instanceof ExitTile) {
      int treasuresAmount =
          grid.stream()
              .flatMap(List::stream)
              .filter(t -> t instanceof ExitLockTile)
              .map(t -> (ExitLockTile) t)
              .findFirst()
              .map(ExitLockTile::treasureAmount)
              .orElse(0);

      if (state.treasures() >= treasuresAmount) {
        recorder.writeCurrentMoveHistory();

        switch (manager.level()) {
          case "level1" -> {
            manager.state(null);
            manager.toLevel("level2");
            return;
          }
          case "level2" -> {
            manager.toVictory();
            return;
          }
          default -> {
            manager.toVictory();
            return;
          }
        }
      }
    }
  }

  public int timeRemaining() {
    return timer.remaining();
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

  public JLabel treasuresCollectedLabel() {
    return treasuresCollectedLabel;
  }

  public JLabel treasuresLeftLabel() {
    return treasuresLeftLabel;
  }

  public AppTimer timer() {
    return timer;
  }
}
