package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Point;
import java.util.List;
import javax.swing.JLabel;
import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;
import nz.ac.wgtn.swen225.lc.recorder.Recorder;
import nz.ac.wgtn.swen225.lc.recorder.TimerMock;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

public class AppController {

  private final GameModel model;
  private final RendererPanel panel;
  private final Recorder recorder = new Recorder(1, new TimerMock());
  private final JLabel timerLabel;
  private final AppTimer timer;

  public GameModel model() {
    return model;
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

    model = new GameModel(new Maze(grid), List.of(new Chap(new Point(8, 8))));

    panel = new RendererPanel(grid, model.getChap());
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
    model.tick();
    recorder.recordMove(model.gameState().maze(), 0, model.getChap());
    panel.refresh();
  }
}
