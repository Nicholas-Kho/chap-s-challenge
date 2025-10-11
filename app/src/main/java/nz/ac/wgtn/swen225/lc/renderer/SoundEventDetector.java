package nz.ac.wgtn.swen225.lc.renderer;

import java.util.List;
import javax.swing.ImageIcon;
import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * Detects sound-related event between two {@link GameState} instances.
 *
 * <p>This class compares the old and new states to determine when to play sound effects - such as
 * collecting treasures, unlocking doors, or moving Chap.
 *
 * <p>It delegates sound playback to {@link SoundManager}.
 *
 * @author Laurie Rolfe
 */
public class SoundEventDetector {

  @FunctionalInterface
  public interface DoorUnlockListener {
    void onDoorUnlocked(int row, int col, ImageIcon fromIcon, ImageIcon toIcon);
  }

  private final DoorUnlockListener listener;

  /** Tracks whether the exit sound has already been played to avoid repeats. */
  private boolean exitSoundPlayed = false;

  /** Prevents spider repetition. */
  private boolean spiderSoundPlayed = false;

  /** Prevents lava sound repetition. */
  private boolean lavaSoundPlayed = false;

  /** Prevents teleport sound detection. */
  private boolean teleportSoundPlayed = false;

  /** Constructs a detector with no listener (for basic sound events). */
  public SoundEventDetector() {
    this(null);
  }

  /**
   * Constructs a detector with a custom listener for door unlock events
   *
   * @param listener A callback listener for door unlock animation.
   */
  public SoundEventDetector(DoorUnlockListener listener) {
    this.listener = listener;
  }

  /**
   * Compares the old and new game states to detect triggered sound events.
   *
   * <p>Handles movement sounds, item pickups, and tile-based state changes.
   *
   * @param oldState The previous game state.
   * @param newState The updated game state.
   */
  public void detect(GameState oldState, GameState newState) {
    if (oldState == null || newState == null) return;

    Chap oldChap = oldState.getChap();
    Chap newChap = newState.getChap();

    // Movement sound
    if (!oldChap.position().equals(newChap.position())) {
      SoundManager.play("move.wav");
    }

    List<List<Tile>> oldGrid = oldState.maze().tiles();
    List<List<Tile>> newGrid = newState.maze().tiles();

    int rows = Math.min(oldGrid.size(), newGrid.size());
    for (int r = 0; r < rows; r++) {
      int cols = Math.min(oldGrid.get(r).size(), newGrid.get(r).size());
      for (int c = 0; c < cols; c++) {
        Tile oldTile = oldGrid.get(r).get(c);
        Tile newTile = newGrid.get(r).get(c);

        // Treasure collected
        if (newTile instanceof TreasureTile newTreasure
            && newTreasure.collected()
            && !(oldTile instanceof TreasureTile oldTreasure && oldTreasure.collected())) {
          SoundManager.play("treasure_collect.wav");
        }

        // Key picked up
        if (newTile instanceof KeyTile newKey
            && newKey.collected()
            && !(oldTile instanceof KeyTile oldKey && oldKey.collected())) {
          SoundManager.play("key_pickup.wav");
        }

        // Door unlocked
        if (newTile instanceof LockedDoorTile newDoor
            && !newDoor.locked()
            && oldTile instanceof LockedDoorTile oldDoor
            && oldDoor.locked()) {
          SoundManager.play("door_unlock.wav");

          if (listener != null) {
            ImageIcon fromIcon = IconsManager.getIcon(oldTile);
            ImageIcon toIcon = IconsManager.getIcon(newTile);
            listener.onDoorUnlocked(r, c, fromIcon, toIcon);
          }
        }

        // Exit lock opened
        if (newTile instanceof ExitLockTile newExit
            && newExit.open()
            && oldTile instanceof ExitLockTile oldExit
            && !oldExit.open()) {
          SoundManager.play("exit_unlock.wav");
        }
      }
    }

    // Spider sound (play once)
    boolean onSpider =
        newState.actors().stream()
            .anyMatch(
                a -> a instanceof Spider && ((Spider) a).position().equals(newChap.position()));
    if (onSpider && !spiderSoundPlayed) {
      SoundManager.play("spider.wav");
      spiderSoundPlayed = true;
    } else if (!onSpider) {
      spiderSoundPlayed = false;
    }

    // Play exit sound when Chap reaches an exit tile (once)
    Tile chapTile = newGrid.get(newChap.position().y).get(newChap.position().x);
    if (chapTile instanceof ExitTile && !exitSoundPlayed) {
      SoundManager.play("exit_reached.wav");
      exitSoundPlayed = true;
    }

    // Lava sound (play once)
    if (chapTile instanceof LavaTile && !lavaSoundPlayed) {
      SoundManager.play("lava.wav");
      lavaSoundPlayed = true;
    } else if (!(chapTile instanceof LavaTile)) {
      lavaSoundPlayed = false;
    }

    // Teleport sound (play once)
    if (chapTile instanceof TeleportTile && !teleportSoundPlayed) {
      SoundManager.play("teleport.wav");
      teleportSoundPlayed = true;
    } else if (!(chapTile instanceof TeleportTile)) {
      teleportSoundPlayed = false;
    }
  }
}
