package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import nz.ac.wgtn.swen225.lc.domain.*;

public class TileFrame extends JPanel {

  public TileFrame(List<List<Tile>> grid) {
    int rows = grid.size();
    int cols = grid.get(0).size();
    setLayout(new GridLayout(rows, cols, 0, 0));
    renderTiles(grid);
  }

  private void renderTiles(List<List<Tile>> grid) {
    removeAll();
    for (List<Tile> row : grid) {
      for (Tile t : row) {
        JLabel label = new JLabel();
        label.setOpaque(true);
        label.setBackground(colorForTile(t.getTileType()));
        add(label);
      }
    }
    revalidate();
    repaint();
  }

  private Color colorForTile(TileType type) {
    return switch (type) {
      case WALL -> Color.DARK_GRAY;
      case EMPTY -> Color.LIGHT_GRAY;
      case KEY -> Color.YELLOW;
      case TREASURE -> Color.ORANGE;
      case EXIT -> Color.GREEN;
      case LOCKED_DOOR -> Color.RED;
      case INFO -> Color.CYAN;
      case EXIT_LOCK -> Color.MAGENTA;
    };
  }
}
