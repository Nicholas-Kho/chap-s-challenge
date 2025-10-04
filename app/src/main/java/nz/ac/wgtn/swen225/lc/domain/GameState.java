package nz.ac.wgtn.swen225.lc.domain;

import java.util.EnumSet;
import java.util.List;

public record GameState(Maze maze, List<Actor> actors, EnumSet<Keys> keys, int treasures) {}
