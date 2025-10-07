package nz.ac.wgtn.swen225.lc.domain;

public record ExitLockTile(boolean open, int treasureAmount) implements Tile {
  /** Creates an ExitLockTile with the specified open state and treasure amount. */
  public ExitLockTile() {
    this(false, 0);
  }

  /**
   * Creates an ExitLockTile with the specified open state and treasure amount.
   *
   * @param treasureAmount the amount of treasure required to open the exit
   */
  public ExitLockTile(int treasureAmount) {
    this(false, treasureAmount);
  }

  /** Creates an ExitLockTile with the specified open state. */
  @Override
  public boolean isWalkable() {
    return open;
  }

  /**
   * Returns the treasure amount required to open the exit.
   *
   * @return the treasure amount
   */
  @Override
  public ExitLockTile switchState() {
    return new ExitLockTile(true, treasureAmount);
  }
}
