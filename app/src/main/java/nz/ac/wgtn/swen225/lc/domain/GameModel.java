package nz.ac.wgtn.swen225.lc.domain;

import java.awt.*;
import java.util.List;

public class GameModel {
  private final GameState gamestate;
  private static int treasuresCollected;
  private Direction dir;

  public GameModel(Maze maze, List<Actor> actors) {
    Keys.resetAll();
    gamestate = new GameState(maze, actors);
  }

  public static int treasuresCollected() {
    return treasuresCollected;
  }

  public static void incrementTreasuresCollected() {
    treasuresCollected++;
  }

  public void setDirection(Direction dir) {
    this.dir = dir;
  }

  public GameState gameState() {
    return gamestate;
  }

  public Chap getChap() {
    Chap chap = null;
    for (Actor actor : gamestate.actors()) {
      if (actor instanceof Chap c) {
        chap = c;
      }
    }
    assert chap != null;
    return chap;
  }

  public GameState tick() {
    return nextState(gamestate);
  }

  public GameState nextState(GameState old) {
    Maze maze = old.maze();
    List<Actor> actors = old.actors();

    Chap chap = getChap();
    Point chapPos = chap.position();
    chapPos.translate(dir.getPos().x, dir.getPos().y);
    Tile currentTile = maze.getTile(chapPos);
    Tile nextTile = maze.getTile(chapPos);
    Point stepPos = null;
    try {
      if (nextTile.isWalkable()) {
        stepPos = chapPos;
      } else {
        stepPos = chapPos;
        throw new IllegalArgumentException();
      }
    } catch (java.lang.Exception e) {
      System.out.println("Walked into an unwalkable tile: " + e.getMessage());
    }
    assert stepPos != null;
    return new GameState(recomputeMaze(nextTile, maze), recomputeActors(stepPos, actors));
  }

  public List<Actor> recomputeActors(Point nextPos, List<Actor> actors) {
    return actors.stream()
        .map(
            actor ->
                switch (actor) {
                  case Chap c -> (Actor) new Chap(nextPos);
                })
        .toList();
  }

  public Maze recomputeMaze(Tile nextTile, Maze maze) {
    // strategy pattern
    return new Maze(
        maze.getTiles().stream()
            .map(
                row ->
                    row.stream()
                        .map(tile -> tile.equals(nextTile) ? tile.switchState() : tile)
                        .toList())
            .toList());
  }
}
