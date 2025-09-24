package nz.ac.wgtn.swen225.lc.renderer;

import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;
import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * Utility class that manages loading and retrieving icons for different {@link Tile} types.
 *
 * <p>This class centralises icon management so that the {@link RendererPanel} only needs to worry
 * about rendering tiles.
 *
 * @author Laurie Rolfe
 */
public class TileIcons {

  private static final Map<String, ImageIcon> icons = new HashMap<>();

  static {
    // Base tiles
    icons.put("WALL", load("renderer/icons/wall.png"));
    icons.put("EMPTY", load("renderer/icons/empty.png"));
    icons.put("TREASURE", load("renderer/icons/treasure.png"));
    icons.put("EXIT", load("renderer/icons/exit.png"));
    icons.put("INFO", load("renderer/icons/info.png"));
    icons.put("EXIT_LOCK", load("renderer/icons/exit_lock.png"));

    // Keys
    icons.put("KEY_RED", load("renderer/icons/key_red.png"));
    icons.put("KEY_BLUE", load("renderer/icons/key_blue.png"));
    icons.put("KEY_GREEN", load("renderer/icons/key_green.png"));
    icons.put("KEY_YELLOW", load("renderer/icons/key_yellow.png"));

    // Doors
    icons.put("DOOR_RED", load("renderer/icons/doorlock_red.png"));
    icons.put("DOOR_BLUE", load("renderer/icons/doorlock_blue.png"));
    icons.put("DOOR_GREEN", load("renderer/icons/doorlock_green.png"));
    icons.put("DOOR_YELLOW", load("renderer/icons/doorlock_yellow.png"));

    // Chap
    icons.put("CHAP_UP", load("renderer/icons/chap_back.png"));
    icons.put("CHAP_DOWN", load("renderer/icons/chap_front.png"));
    icons.put("CHAP_LEFT", load("renderer/icons/chap_left.png"));
    icons.put("CHAP_RIGHT", load("renderer/icons/chap_right.png"));
  }

  private TileIcons() {
    // Prevent instantiation
  }

  private static ImageIcon load(String path) {
    var url = TileIcons.class.getClassLoader().getResource(path);
    if (url == null) throw new IllegalArgumentException("Missing icon: " + path);
    return new ImageIcon(url);
  }

  public static ImageIcon getChapIcon(Direction dir) {
    return icons.get("CHAP_" + dir.name());
  }

  /**
   * Get the icon corresponding to a given tile.
   *
   * @param tile the tile to fetch an icon for
   * @return an {@link ImageIcon} representing that tile
   */
  public static ImageIcon getIcon(Tile tile) {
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
