package nz.ac.wgtn.swen225.lc.renderer;

import java.util.List;
import nz.ac.wgtn.swen225.lc.domain.*;

public class SoundEventDetector {

  private boolean exitSoundPlayed = false;

  public void detect(GameState oldState, GameState newState) {
    if (oldState == null || newState == null) return;

    Chap oldChap = oldState.getChap();
    Chap newChap = newState.getChap();

    if (!oldChap.position().equals(newChap.position())) {
      SoundManager.play("move.wav");
    }

    List<List<Tile>> oldGrid = oldState.maze().tiles();
    List<List<Tile>> newGrid = newState.maze().tiles();

    int rows = newGrid.size();
    int cols = newGrid.get(0).size();

    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        Tile oldTile = oldGrid.get(r).get(c);
        Tile newTile = newGrid.get(r).get(c);

        if (newTile instanceof TreasureTile newTreasure
            && newTreasure.collected()
            && !(oldTile instanceof TreasureTile oldTreasure && oldTreasure.collected())) {
          SoundManager.play("treasure_collect.wav");
        }

        if (newTile instanceof KeyTile newKey
            && newKey.collected()
            && !(oldTile instanceof KeyTile oldKey && oldKey.collected())) {
          SoundManager.play("key_pickup.wav");
        }

        if (newTile instanceof LockedDoorTile newDoor
            && !newDoor.locked()
            && oldTile instanceof LockedDoorTile oldDoor
            && oldDoor.locked()) {
          SoundManager.play("door_unlock.wav");
        }

        if (newTile instanceof ExitLockTile newExit
            && newExit.open()
            && oldTile instanceof ExitLockTile oldExit
            && !oldExit.open()) {
          SoundManager.play("exit_unlock.wav");
        }
      }
    }

    Tile chapTile = newGrid.get(newChap.position().y).get(newChap.position().x);
    if (chapTile instanceof ExitTile && !exitSoundPlayed) {
      SoundManager.play("exit_reached.wav");
      exitSoundPlayed = true;
    }
  }
}
