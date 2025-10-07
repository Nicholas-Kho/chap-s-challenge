package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Point;
import java.util.List;
import javax.swing.JLabel;
import nz.ac.wgtn.swen225.lc.domain.Chap;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.domain.GameModel;
import nz.ac.wgtn.swen225.lc.domain.GameState;
import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.domain.Tile;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

public class AppController {

  private final GameModel model;
  private GameState state;
  private final RendererPanel panel;
  // private final Recorder recorder = new Recorder(1, new TimerMock());
  private final JLabel timerLabel;
  private final AppTimer timer;

  /**
   * @param manager
   * @param level
   */
  public AppController(final AppStateManager manager, final String level) {
    final List<List<Tile>> grid = GsonMazeLoader.loadMaze(level);

    model = new GameModel(new Maze(grid), List.of(new Chap(new Point(10, 9))));
    state = model.startState();

    panel = new RendererPanel(state);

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
    model.setDirection(dir);
    if (dir != state.direction() && dir != Direction.NONE) {
      model.instant(true);
      state = model.nextState(state, false);
      panel.refresh(state);
    }
  }

  public void tick() {
    state = model.nextState(state, true);
    panel.refresh(state);
    // recorder.recordMove(state.maze(), 0, state.getChap());
    model.instant(false);
  }

  public GameModel model() {
    return model;
  }

  public GameState state() {
    return state;
  }

  public void state(final GameState state) {
    this.state = state;
  }

  public RendererPanel panel() {
    return panel;
  }

  // public Recorder recorder() {
  //   return recorder;
  // }

  public JLabel timerLabel() {
    return timerLabel;
  }

  public AppTimer timer() {
    return timer;
  }
}
