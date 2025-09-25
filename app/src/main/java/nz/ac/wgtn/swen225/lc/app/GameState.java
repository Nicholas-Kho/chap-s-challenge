package nz.ac.wgtn.swen225.lc.app;

import java.awt.Point;
import java.awt.event.KeyEvent;
import nz.ac.wgtn.swen225.lc.domain.Chap;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;
import nz.ac.wgtn.swen225.lc.recorder.Recorder;
import nz.ac.wgtn.swen225.lc.recorder.TimerMock;
import nz.ac.wgtn.swen225.lc.renderer.RendererPanel;

public class GameState {
  private final AppStateManager manager;
  private final String levelName;
  private final Point playerPos;

  private Maze maze;
  private Chap chap;
  private RendererPanel panel;
  private KeyStrokes keys;
  private int timer = 0; /* Replace with actual timer */
  private Recorder recorder =
      new Recorder(1, new TimerMock() /* Replace with real timer reference */);

  public KeyStrokes keys() {
    return keys;
  }

  public Maze maze() {
    return maze;
  }

  public Chap chap() {
    return chap;
  }

  public RendererPanel panel() {
    return panel;
  }

  public GameState(final AppStateManager manager, final String level, final Point start) {
    this.manager = manager;
    this.levelName = level;
    this.playerPos = start;

    final var grid = GsonMazeLoader.loadMaze(level);

    chap = new Chap(start);
    chap.setDirection(Direction.DOWN);

    maze = new Maze(grid);

    panel = new RendererPanel(grid, chap);
    panel.setSize(800, 800);

    keys =
        new KeyStrokes() {
          {
            setAction(KeyEvent.VK_SPACE, manager::toPause, () -> {});
            setAction(KeyEvent.VK_LEFT, () -> move(Direction.LEFT), () -> {});
            setAction(KeyEvent.VK_RIGHT, () -> move(Direction.RIGHT), () -> {});
            setAction(KeyEvent.VK_UP, () -> move(Direction.UP), () -> {});
            setAction(KeyEvent.VK_DOWN, () -> move(Direction.DOWN), () -> {});
            setAction(
                KeyEvent.VK_1,
                () -> {},
                () -> {
                  recorder.writeCurrentMoveHistory();
                }); /* For debugging */
            setAction(
                KeyEvent.VK_2,
                () -> {},
                () -> {
                  recorder.readJsonHistory("2.json");
                });
          }
        };
  }

  private void move(final Direction dir) {
    maze.moveChap(chap, dir);
    panel.refresh();

    timer++; /* Remove once real timer implementation is complete */
    recorder.recordMove(maze, timer, chap);
  }
}
