package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * A Swing panel that renders a 2D grid of {@link Tile} objects along with the player character
 * (Chap).
 *
 * <p>This class uses a {@link GridLayout} so that tiles automatically scale to fit the panel size.
 * Each {@link Tile} is displayed using a {@link JLabel} that draws a scaled icon for the tile. If
 * Chap occupies a tile, Chap's icon is drawn on top of the tile icon.
 *
 * <p>The panel shows a fixed {@link #VIEW_SIZE}x{@link #VIEW_SIZE} viewport centered on Chap. Tiles
 * outside this viewport are not rendered.
 *
 * <p>Icons are provided by the {@link IconsManager} utility class and are automatically scaled to
 * fit each JLabel.
 *
 * @author Laurie Rolfe
 */
public class RendererPanel extends JPanel {

  /** The current Game State */
  private GameState state;

  private boolean exitSoundPlayed = false;

  /** Size of the viewport size, used for centering on Chap. */
  private static final int VIEW_SIZE = 9;

  /** Half the viewport size, used for centering on Chap. */
  private static final int HALF_VIEW = VIEW_SIZE / 2;

  /**
   * Constructs a new {@code RendererPanel} for a given {@link GameState}
   *
   * <p>The panel is initially populated with the tile icons and a viewport centered on Chap's
   * starting position.
   *
   * @param state A record representing the current levels state.
   */
  public RendererPanel(GameState state) {
    this.state = state;
    setLayout(new GridLayout(VIEW_SIZE, VIEW_SIZE, 0, 0));
    renderTiles();
  }

  /**
   * Renders the tiles and Chap onto the panel.
   *
   * <p>This method calculates a viewport of size {@link #VIEW_SIZE}x{@link #VIEW_SIZE} centered on
   * Chap's current position, creates a {@link JLabel} for each visible tile, and draws the
   * corresponding the tile icon. If Chap is on a tile, his icon is drawn on top of the tile icon.
   *
   * <p>Existing components are removed before re-rendering.
   */
  private void renderTiles() {
    removeAll();

    Chap chap = state.getChap();
    List<List<Tile>> grid = state.maze().tiles();

    int centerX = chap.position().x;
    int centerY = chap.position().y;

    int startRow = Math.max(0, Math.min(centerY - HALF_VIEW, grid.size() - VIEW_SIZE));
    int startCol = Math.max(0, Math.min(centerX - HALF_VIEW, grid.get(0).size() - VIEW_SIZE));
    int endRow = Math.min(grid.size(), startRow + VIEW_SIZE);
    int endCol = Math.min(grid.get(0).size(), startCol + VIEW_SIZE);

    for (int r = startRow; r < endRow; r++) {
      for (int c = startCol; c < endCol; c++) {
        Tile t = grid.get(r).get(c);

        // Replace collected/used tiles with EmptyTile
        Tile renderTile = t;
        if ((t instanceof TreasureTile treasure && treasure.collected())
            || (t instanceof KeyTile keyTile && keyTile.collected())
            || (t instanceof LockedDoorTile door && !door.locked())
            || (t instanceof ExitLockTile exit && exit.open())) {
          renderTile = new EmptyTile();
        }

        ImageIcon tileIcon = IconsManager.getIcon(renderTile);
        final ImageIcon finalTileIcon = tileIcon;
        final int row = r;
        final int col = c;

        JLabel label =
            new JLabel() {
              @Override
              protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(finalTileIcon.getImage(), 0, 0, getWidth(), getHeight(), this);

                Chap currentChap = state.getChap();
                if (currentChap.position().x == col && currentChap.position().y == row) {
                  ImageIcon chapIcon = IconsManager.getChapIcon(state.direction());
                  g.drawImage(chapIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
                }
              }
            };

        label.setBorder(null);
        add(label);
      }
    }

    revalidate();
    repaint();
  }

  private void detectSoundEvents(GameState oldState, GameState newState) {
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

        Tile chapTile = newGrid.get(newChap.position().y).get(newChap.position().x);
        if (chapTile instanceof ExitTile && !exitSoundPlayed) {
          SoundManager.play("exit_reached.wav");
          exitSoundPlayed = true;
        }
      }
    }
  }

  /**
   * Refreshed the viewport to reflect any changes in Chap's position or the tile grid.
   *
   * <p>This method simply calls {@link #renderTiles()} to redraw all visible tiles and Chap.
   *
   * @param state Set the current state to render
   */
  public void refresh(GameState newState) {
    detectSoundEvents(this.state, newState);
    this.state = newState;
    renderTiles();
  }
}
