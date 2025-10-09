package nz.ac.wgtn.swen225.lc.domain;

import java.util.List;

/** Represents the state of the game, including the maze, actors, keys, direction, and treasures. */
public record GameState(
    Maze maze,
    List<Actor> actors,
    List<Keys> keys,
    Direction direction,
    Direction validDirection,
    int treasures) {
  public Chap getChap() {
    return actors.stream()
        .filter(Chap.class::isInstance)
        .map(Chap.class::cast)
        .findFirst()
        .orElseThrow(() -> new AssertionError("No Chap Found"));
  }
}
