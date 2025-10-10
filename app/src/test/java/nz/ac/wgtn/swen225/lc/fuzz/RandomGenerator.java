package nz.ac.wgtn.swen225.lc.fuzz;

import java.util.Random;
import nz.ac.wgtn.swen225.lc.domain.Direction;

/** Generates random Direction arrays for fuzz testing */
public class RandomGenerator {

  private final Random random;
  private Direction lastDirection = null;
  private int sameDirectionCount = 0;

  public RandomGenerator() {
    this.random = new Random();
  }

  public RandomGenerator(long seed) {
    this.random = new Random(seed);
  }

  /**
   * Generates a random array of directions
   *
   * @param minMoves minimum number of moves
   * @param maxMoves maximum number of moves
   * @return array of random directions
   */
  public Direction[] generate(int minMoves, int maxMoves) {
    int numMoves = random.nextInt(maxMoves - minMoves + 1) + minMoves;
    Direction[] moves = new Direction[numMoves];
    Direction[] directions = Direction.values();

    for (int i = 0; i < numMoves; i++) {
      moves[i] = generateSmartDirection(directions);
    }
    return moves;
  }

  /** Generates directions with various exploration strategies */
  private Direction generateSmartDirection(Direction[] directions) {
    int strategy = random.nextInt(100);

    if (strategy < 40) {
      return randomDirection(directions);
    } else if (strategy < 60 && lastDirection != null && sameDirectionCount < 5) {
      sameDirectionCount++;
      return lastDirection;
    } else if (strategy < 75 && lastDirection != null) {
      sameDirectionCount = 0;
      Direction reversed = reverseDirection(lastDirection);
      lastDirection = reversed;
      return reversed;
    } else if (strategy < 90 && lastDirection != null) {
      sameDirectionCount = 0;
      Direction turned = turnDirection(lastDirection);
      lastDirection = turned;
      return turned;
    } else {
      sameDirectionCount = 0;
      return randomDirection(directions);
    }
  }

  /** Pure random direction */
  private Direction randomDirection(Direction[] directions) {
    Direction dir = directions[random.nextInt(directions.length)];
    lastDirection = dir;
    sameDirectionCount = 1;
    return dir;
  }

  /** Reverses a direction (UP -> DOWN, LEFT -> RIGHT, etc.) */
  private Direction reverseDirection(Direction dir) {
    return switch (dir) {
      case UP -> Direction.DOWN;
      case DOWN -> Direction.UP;
      case LEFT -> Direction.RIGHT;
      case RIGHT -> Direction.LEFT;
      case NONE -> Direction.NONE;
    };
  }

  /** Turns 90 degrees left or right from current direction */
  private Direction turnDirection(Direction dir) {
    boolean turnLeft = random.nextBoolean();
    return switch (dir) {
      case UP -> turnLeft ? Direction.LEFT : Direction.RIGHT;
      case DOWN -> turnLeft ? Direction.RIGHT : Direction.LEFT;
      case LEFT -> turnLeft ? Direction.DOWN : Direction.UP;
      case RIGHT -> turnLeft ? Direction.UP : Direction.DOWN;
      case NONE -> turnLeft ? Direction.NONE : Direction.NONE;
    };
  }

  /**
   * Generates a random array of directions with default range (50-200)
   *
   * @return array of random directions
   */
  public Direction[] generate() {
    return generate(50, 200);
  }
}
