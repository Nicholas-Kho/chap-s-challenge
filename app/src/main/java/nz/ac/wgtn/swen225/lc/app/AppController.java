package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Point;
import java.lang.reflect.Type;
import java.util.List;
import javax.swing.*;
import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;
import nz.ac.wgtn.swen225.lc.recorder.*;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

public class AppController {

  private GameModel model;
  private GameState state;
  private final RendererPanel panel;
  private final Recorder<Move<ChapData>> recorder;
  private final JLabel timerLabel;
  private final AppTimer timer;
  private int offset = 0;
  private final RecorderTimer recorderTimer = new RecorderTimer();

  public GameModel model() {
    return model;
  }

  public GameState state() {
    return state;
  }

  public RendererPanel panel() {
    return panel;
  }

  public Recorder recorder() {
    return recorder;
  }

  public JLabel timerLabel() {
    return timerLabel;
  }

  public AppTimer timer() {
    return timer;
  }

  public AppController(final AppStateManager manager, final String level) {
    final List<List<Tile>> grid = GsonMazeLoader.loadMaze(level);

    /* Initialize the Recorder */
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

    model = new GameModel(new Maze(grid), List.of(new Chap(new Point(10, 9))));
    state = model.startState();

    panel = new RendererPanel(state);
    panel.setSize(800, 800);

    timerLabel = new JLabel("60s");
    timerLabel.setFont(Fonts.FONDAMENTO_REGULAR.sized(50));
    timerLabel.setForeground(Color.WHITE);
    timerLabel.setBounds(AppPanel.SIZE.width - 120, 20, 300, 100);

    timer =
        new AppTimer(
            60,
            e -> {
              AppTimer t = (AppTimer) e.getSource();
              timerLabel.setText(t.remaining() + "s");
            },
            manager::toGameOver);
  }

  public void tick() {
    state = model.nextState(state);
    panel.refresh(state);
    recorderTimer.increment();
  }

  public void recordMove() {
    recorder.recordMove(
        recorderTimer.tick(),
        new Move(
            recorderTimer.tick(),
            new ChapData(
                state.getChap(), /* state.maze(),*/ recorderTimer.tick(), state.direction())));
  }

  /*
  Old versions that works when move still stored the Maze. Keep for fallback (in case using just the directions doesn't work.)
  public void incrementOffset() {
    offset++;
    loadState();
  }

  public void decrementOffset() {
    offset -= 1;
    loadState();
  }

  public void loadState() {
    // Note: just loads the latest move from the chosen history for development purposes (1.json).
    System.out.println("AppController.java: Attempted to load state (recorder)");
    ChapData latest = recorder.fetchMove(offset).move();
    System.out.println("Loaded move at tick " + latest.tick());
    GameState tempState =
        new GameState(
            latest.maze(),
            List.of(latest.chap()),
            state.keys(),
            latest.direction(),
            state.treasures());
    model = new GameModel(latest.maze(), List.of(latest.chap()));
    state = tempState;
    SwingUtilities.invokeLater(
        () -> {
          panel.refresh(state);
          panel.repaint();
        });
  }

   */
}
