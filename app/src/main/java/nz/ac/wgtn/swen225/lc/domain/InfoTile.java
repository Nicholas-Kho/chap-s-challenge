package nz.ac.wgtn.swen225.lc.domain;

/**
 * Represents an info tile in the game. An InfoTile is a tile that contains information for the
 * player.
 */
public record InfoTile(String info) implements Tile {}
