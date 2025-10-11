package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.util.List;
import javax.swing.JLabel;
import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.recorder.*;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

/**
 * Represents the gameplay state of the application for a specific level.
 *
 * <p>This class manages the game loop, user input, timers, treasures, and the recording of moves
 * for replay. It also handles transitions to game over, level completion, and victory states.
 *
 * @see AppStateManager
 * @see AppController
 * @see RendererPanel
 * @see AppTimer
 * @see Recorder
 * @see ChapData
 * @author Piper Inns Hall
 */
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

  /**
   * Constructs a new gameplay state for the given level.
   *
   * @param manager the {@link AppStateManager} managing the game
   * @param level the ID of the level to play
   */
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

  /**
   * Constructs a gameplay state from a previously saved game.
   *
   * @param manager the {@link AppStateManager} managing the game
   * @param loadedState the saved {@link GameState} to load
   * @param timeRemaining the remaining time in seconds
   * @param levelId the ID of the level being loaded
   */
  public GameplayState(
      final AppStateManager manager, GameState loadedState, int timeRemaining, String levelId) {
    this.manager = manager;
    controller = new AppController(loadedState);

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

  /** Moves Chap in the specified direction and refreshes the renderer panel. */
  public void move(Direction dir) {
    controller.move(dir);
    panel.refresh(controller.state());
  }

  /** Returns the next unique move ID. */
  private int nextId() {
    return ++moveId;
  }

  /** Advances the game state by one tick, updates labels, and checks level progress. */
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

  /** Records a move in the {@link Recorder} with the given direction. */
  public void record(Direction dir) {
    int id = nextId();
    recorder.recordMove(id, new Move<>(id, new ChapData(controller.state().getChap(), id, dir)));
  }

  /** Checks the level state for collisions, exit conditions, and transitions. */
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

  /** Returns the remaining time in seconds on the game timer. */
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
