package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

  private static final Map<String, ImageIcon> icons = new HashMap<>();

  static {
    icons.put("WALL", load("renderer/icons/wall.png"));
    icons.put("EMPTY", load("renderer/icons/empty.png"));
    icons.put("TREASURE", load("renderer/icons/treasure.png"));
    icons.put("EXIT", load("renderer/icons/exit.png"));
    icons.put("INFO", load("renderer/icons/info.png"));
    icons.put("EXIT_LOCK", load("renderer/icons/exit_lock.png"));

    icons.put("KEY_RED", load("renderer/icons/key_red.png"));
    icons.put("KEY_BLUE", load("renderer/icons/key_blue.png"));
    icons.put("KEY_GREEN", load("renderer/icons/key_green.png"));
    icons.put("KEY_YELLOW", load("renderer/icons/key_yellow.png"));

    icons.put("DOOR_RED", load("renderer/icons/doorlock_red.png"));
    icons.put("DOOR_BLUE", load("renderer/icons/doorlock_blue.png"));
    icons.put("DOOR_GREEN", load("renderer/icons/doorlock_green.png"));
    icons.put("DOOR_YELLOW", load("renderer/icons/doorlock_yellow.png"));
  }

  private static ImageIcon load(String path) {
    var url = RendererPanel.class.getClassLoader().getResource(path);
    if (url == null) throw new IllegalArgumentException("Missing icon: " + path);
    return new ImageIcon(url);
  }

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
        ImageIcon baseIcon = iconForTile(t);
        JLabel label =
            new JLabel() {
              @Override
              protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(baseIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
              }
            };
        label.setBorder(null);
        add(label);
      }
    }
    revalidate();
    repaint();
  }

  private ImageIcon iconForTile(Tile tile) {
    return switch (tile.getTileType()) {
      case WALL -> icons.get("WALL");
      case EMPTY -> icons.get("EMPTY");
      case TREASURE -> icons.get("TREASURE");
      case EXIT -> icons.get("EXIT");
      case INFO -> icons.get("INFO");
      case EXIT_LOCK -> icons.get("EXIT_LOCK");
      case KEY -> {
        KeyTile key = (KeyTile) tile;
        yield icons.get("KEY_" + key.getColor().name());
      }
      case LOCKED_DOOR -> {
        LockedDoorTile door = (LockedDoorTile) tile;
        yield icons.get("DOOR_" + door.getColor().name());
      }
    };
  }
}
