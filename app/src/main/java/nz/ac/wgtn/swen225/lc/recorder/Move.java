package nz.ac.wgtn.swen225.lc.recorder;

/**
 * Move tuple class that stores the tick and a generic data type. Allows the recorder to store the
 * tick with any type of replay data.
 *
 * @param tick
 * @param move
 * @param <T> Author: Nick Kho 300664178
 */
public record Move<T>(int tick, T move) {}
