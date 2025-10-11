package nz.ac.wgtn.swen225.lc.app;

import nz.ac.wgtn.swen225.lc.domain.Chap;
import nz.ac.wgtn.swen225.lc.domain.Direction;

/**
 * A simple data container representing the state of Chap at a given tick.
 *
 * <p>Stores a reference to the {@link Chap} object, the tick number, and the {@link Direction} Chap
 * was moving in at that tick.
 *
 * @param chap the {@link Chap} character
 * @param tick the current tick number
 * @param direction the direction {@code chap} is moving
 * @author Piper Inns Hall
 */
public record ChapData(Chap chap, int tick, Direction direction) {}
