package nz.ac.wgtn.swen225.lc.app;

import java.awt.Point;
import java.util.List;
import nz.ac.wgtn.swen225.lc.domain.*;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;

public class AppController {

  private final GameModel model;
  private GameState state;

  /** Track if an instant move has been used in this tick */
  private boolean instantUsedThisTick = false;

  public AppController(final String level) {
    final List<List<Tile>> grid = GsonMazeLoader.loadMaze(level);

    model = new GameModel(new Maze(grid), List.of(new Chap(new Point(10, 9))));
    state = model.startState();
  }

  public void move(Direction dir) {
    model.setDirection(dir);

    // Only allow one instant move per tick
    if (!instantUsedThisTick && dir != state.direction() && dir != Direction.NONE) {
      model.instant(true);
      state = model.nextState(state, false);
      instantUsedThisTick = true;
    }
  }

  public void tick() {
    state = model.nextState(state, true);
    model.instant(false);
    instantUsedThisTick = false;
  }

  public GameModel model() {
    return model;
  }

  public GameState state() {
    return state;
  }
}
