package nz.ac.wgtn.swen225.lc.domain;

public class GameController {
  private GameState gamestate;
  private Direction dir;

  GameController(Maze maze, List<Actor> actors) {
    Keys.resetAll();
    gamestate = new GameState(maze, actors);
  }

  public void setDirection(Direction dir) {
    this.dir = dir;
  }

  GameState getGamestate() {
    return gamestate;
  }

  public void tick() {}

  public GameState nextState(GameState old) {
    Maze maze = old.maze();
    List<Actor> actors = old.actors();

    Chap chap;
    for (Actor actor : actors) {
      if (actor instanceof Chap c) {
        chap = c;
      }
    }
    Point chapPos = chap.position();
    Tile nextTile = maze.getTile(chapPos + dir.getP());
    /*   switch(nextTile){
      case KeyTile k ->
    }*/
    //
    //    Chap chap1 = new Chap(dir.p);
    return new GameState(maze, actors);
  }
}
