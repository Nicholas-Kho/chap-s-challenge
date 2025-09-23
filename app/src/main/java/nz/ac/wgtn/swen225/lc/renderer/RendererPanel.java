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
 * color based on its {@link TileType}
 *
 * <p>In the full game, the color-based rendering should be replaced by proper icons and potentially
 * animations.
 *
 * @author Laurie
 */
public class RendererPanel extends JPanel {

  /**
   * Constructs a new {@code TileFrame} and renders the given tile grid.
   *
   * @param grid a 2D list of tiles to be displayed
   */
  public RendererPanel(List<List<Tile>> grid) {
    int rows = grid.size();
    int cols = grid.get(0).size();
    setLayout(new GridLayout(rows, cols, 0, 0));
    renderTiles(grid);
  }

  /**
   * Render the given tile grid to the panel. Each {@link Tile} is mapped to a {@link JLabel} with a
   * background color.
   *
   * @param grid a 2D list of tiles to render
   */
  private void renderTiles(List<List<Tile>> grid) {
    removeAll();
    for (List<Tile> row : grid) {
      for (Tile t : row) {
        JLabel label = new JLabel();
        label.setOpaque(true);
        label.setBackground(colorForTile(t));
        add(label);
      }
    }
    revalidate();
    repaint();
  }

  /**
   * Returns a placeholder color for the given tile type. In the full game, these should be replaced
   * with images or custom icons.
   *
   * @param type the type of the type
   * @return the color used to represent the tile
   */
  private Color colorForTile(Tile tile) {
    TileType type = tile.getTileType();
    return switch (type) {
      case WALL -> Color.DARK_GRAY;
      case EMPTY -> Color.LIGHT_GRAY;
      case KEY -> {
        KeyTile key = (KeyTile) tile;
        yield switch (key.getColor()) {
          case RED -> Color.RED;
          case BLUE -> Color.BLUE;
          case GREEN -> Color.GREEN;
          case YELLOW -> Color.YELLOW;
        };
      }
      case TREASURE -> Color.ORANGE;
      case EXIT -> Color.GREEN;
      case LOCKED_DOOR -> {
        LockedDoorTile door = (LockedDoorTile) tile;
        yield switch (door.getColor()) {
          case RED -> Color.RED;
          case BLUE -> Color.BLUE;
          case GREEN -> Color.GREEN;
          case YELLOW -> Color.YELLOW;
        };
      }
      case INFO -> Color.CYAN;
      case EXIT_LOCK -> Color.MAGENTA;
    };
  }
}
