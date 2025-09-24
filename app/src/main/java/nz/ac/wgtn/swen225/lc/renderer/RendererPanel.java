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

  /**
   * Constructs a new {@code RendererPanel} and renders the given tile grid.
   *
   * @param grid a 2D list of tiles to be displayed
   */
  public RendererPanel(List<List<Tile>> grid, Chap chap) {
    this.grid = grid;
    this.chap = chap;
    int rows = grid.size();
    int cols = grid.get(0).size();
    setLayout(new GridLayout(rows, cols, 0, 0));
    renderTiles();
  }

  /**
   * Render the given tile grid to the panel. Each {@link Tile} is mapped to a {@link JLabel} with a
   * scaled icon.
   *
   * @param grid a 2D list of tiles to render
   */
  private void renderTiles() {
    removeAll();
    for (int r = 0; r < grid.size(); r++) {
      List<Tile> row = grid.get(r);
      for (int c = 0; c < row.size(); c++) {
        Tile t = row.get(c);

        ImageIcon tileIcon = TileIcons.getIcon(t);
        ImageIcon chapIcon = null;

        if (chap.getPosition().x == c && chap.getPosition().y == r) {
          chapIcon = TileIcons.getChapIcon(Direction.DOWN);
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

  public void refresh() {
    renderTiles();
  }
}
