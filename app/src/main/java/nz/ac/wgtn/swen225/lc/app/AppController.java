package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Point;
import java.util.List;
import javax.swing.*;
import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;
import nz.ac.wgtn.swen225.lc.recorder.Move;
import nz.ac.wgtn.swen225.lc.recorder.Recorder;
import nz.ac.wgtn.swen225.lc.recorder.TimerMock;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

public class AppController {

  private GameModel model;
  private GameState state;
  private final RendererPanel panel;
  private final Recorder recorder = new Recorder(1, new TimerMock());
  private final JLabel timerLabel;
  private final AppTimer timer;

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
    recorder.recordMove(state.maze(), 0, state.getChap());
  }

  public void loadState(int tick) {
    // Note: just loads the latest move from the chosen history for development purposes (1.json).
    System.out.println("AppController.java: Attempted to load state (recorder)");
    Move latest = recorder.fetchMove(tick);
    GameState tempState =
        new GameState(
            latest.maze(), state.actors(), state.keys(), state.direction(), state.treasures());
    // state = tempState;
    model = new GameModel(latest.maze(), List.of(latest.chap()));
    state = tempState;
    SwingUtilities.invokeLater(
        () -> {
          panel.refresh(state);
          panel.repaint();
        });
    // state = model.nextState(tempState);
    // panel.refresh(state);
  }
}
