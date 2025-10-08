package nz.ac.wgtn.swen225.lc.app;

import java.awt.Point;
import java.util.List;
import nz.ac.wgtn.swen225.lc.domain.Chap;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.domain.GameModel;
import nz.ac.wgtn.swen225.lc.domain.GameState;
import nz.ac.wgtn.swen225.lc.domain.Maze;
import nz.ac.wgtn.swen225.lc.domain.Tile;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;

public class AppController {

  private final GameModel model;
  private GameState state;

  /**
   * @param manager
   * @param level
   */
  public AppController(final String level) {
    final List<List<Tile>> grid = GsonMazeLoader.loadMaze(level);

    model = new GameModel(new Maze(grid), List.of(new Chap(new Point(10, 9))));
    state = model.startState();
  }

  public void move(Direction dir) {
    model.setDirection(dir);
    if (dir != state.direction() && dir != Direction.NONE) {
      model.instant(true);
      state = model.nextState(state, false);
    }
  }

  public void tick() {
    state = model.nextState(state, true);
    // recorder.recordMove(state.maze(), 0, state.getChap());
    model.instant(false);
  }

  public GameModel model() {
    return model;
  }

  public GameState state() {
    return state;
  }

  // public Recorder recorder() {
  //   return recorder;
  // }

}
