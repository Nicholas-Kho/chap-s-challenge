package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * A Swing panel that renders a 2D grid of {@link Tile} objects.
 *
 * <p>This class uses a {@link GridLayout} so that tiles automatically scale to fit the available
 * panel space. Each {@link Tile} is represented visually by a {@link JLabel} with a background
 * image based on its type.
 *
 * @author Laurie Rolfe
 */
public class RendererPanel extends JPanel {

  private final List<List<Tile>> grid;
  private final Chap chap;

  private static final int VIEW_SIZE = 9;
  private static final int HALF_VIEW = VIEW_SIZE / 2;

  private Direction lastDir = Direction.DOWN;

  /**
   * Constructs a new {@code RendererPanel} and renders the given tile grid.
   *
   * @param grid a 2D list of tiles to be displayed
   */
  public RendererPanel(List<List<Tile>> grid, Chap chap) {
    this.grid = grid;
    this.chap = chap;
    setLayout(new GridLayout(VIEW_SIZE, VIEW_SIZE, 0, 0));
    renderTiles();
  }

  /** Set Chap's facing direction. */
  public void setLastDir(Direction dir) {
    this.lastDir = dir;
  }

  /**
   * Render the given tile grid to the panel. Each {@link Tile} is mapped to a {@link JLabel} with a
   * scaled icon.
   *
   * @param grid a 2D list of tiles to render
   */
  private void renderTiles() {
    removeAll();

    int centerX = chap.getPosition().x;
    int centerY = chap.getPosition().y;

    int startRow = Math.max(0, Math.min(centerY - HALF_VIEW, grid.size() - VIEW_SIZE));
    int startCol = Math.max(0, Math.min(centerX - HALF_VIEW, grid.get(0).size() - VIEW_SIZE));
    int endRow = Math.min(grid.size(), startRow + VIEW_SIZE);
    int endCol = Math.min(grid.get(0).size(), startCol + VIEW_SIZE);

    for (int r = startRow; r < endRow; r++) {
      for (int c = startCol; c < endCol; c++) {
        Tile t = grid.get(r).get(c);

        ImageIcon tileIcon = TileIcons.getIcon(t);
        ImageIcon chapIcon = null;

        if (chap.getPosition().x == c && chap.getPosition().y == r) {
          chapIcon = TileIcons.getChapIcon(lastDir);
        }

        final ImageIcon finalTileIcon = tileIcon;
        final ImageIcon finalChapIcon = chapIcon;

        JLabel label =
            new JLabel() {
              @Override
              protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(finalTileIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
                if (finalChapIcon != null) {
                  g.drawImage(finalChapIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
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

  /** Refresh the grid after a move. */
  public void refresh() {
    renderTiles();
  }
}
