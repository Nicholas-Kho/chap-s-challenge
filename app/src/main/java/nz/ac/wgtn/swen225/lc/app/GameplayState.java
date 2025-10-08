package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import javax.swing.JLabel;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

public class GameplayState {

  private final AppController controller;
  private final RendererPanel panel;
  private final JLabel timerLabel;
  private final AppTimer timer;

  /**
   * @param manager
   * @param level
   */
  public GameplayState(final AppStateManager manager, final String level) {
    controller = new AppController(level);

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

  public void tick() {
    controller.tick();
    panel.refresh(controller.state());
  }

  public AppController controller() {
    return controller;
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
