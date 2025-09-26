package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Point;
import java.util.List;
import javax.swing.JLabel;
import nz.ac.wgtn.swen225.lc.domain.Chap;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.domain.GameState;
import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.domain.Tile;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;
import nz.ac.wgtn.swen225.lc.recorder.Recorder;
import nz.ac.wgtn.swen225.lc.recorder.TimerMock;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

public class AppGameState {

  private GameState state;
  private RendererPanel panel;
  private Recorder recorder = new Recorder(1, new TimerMock());
  private JLabel timerLabel;
  private AppTimer timer;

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

  public AppGameState(final AppStateManager manager, final String level, final Point start) {
    final List<List<Tile>> grid = GsonMazeLoader.loadMaze(level);

    state = new GameState(new Maze(grid), new Chap(start));
    state.getChap().setDirection(Direction.DOWN);

    panel = new RendererPanel(grid, state.getChap());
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

  public void move(final Direction dir) {
    state.getMaze().moveChap(state.getChap(), dir);
    recorder.recordMove(state.getMaze(), 0, state.getChap());
    panel.refresh();
  }
}
