package nz.ac.wgtn.swen225.lc.domain;

import java.util.List;

public record GameState(Maze maze, List<Actor> actors) {}
