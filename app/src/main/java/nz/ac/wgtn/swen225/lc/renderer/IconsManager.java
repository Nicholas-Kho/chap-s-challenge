package nz.ac.wgtn.swen225.lc.renderer;

import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;
import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * Utility class that manages loading and caching {@link ImageIcon}s for different {@link Tile}
 * types and the player character (Chap) facing different directions.
 *
 * <p>This class centralises icon management, so that the {@link RendererPanel} only needs to
 * request the appropriate icons for rendering without worrying about file paths or caching.
 *
 * <p>Icons are cached in memory after the first load for efficiency.
 *
 * <p>All methods are expected to be stored in the "renderer/icons/" resource folder.
 *
 * <p>All methods are static and the class cannot be instantiated.
 *
 * @author Laurie Rolfe
 */
public class IconsManager {

  /** Cache of loaded icons to avoid reloading the disk multiple times. */
  private static final Map<String, ImageIcon> iconCache = new HashMap<>();

  /** Private constructor to prevent instantiation. */
  private IconsManager() {
    // Prevent instantiation
  }

  /**
   * Load an icon from the given path, caching it if not already loaded.
   *
   * @param path the relative path to the icon resource
   * @return an {@link ImageIcon} loaded from the specified path
   * @throws IllegalArgumentException if the resource cannot be found
   */
  private static ImageIcon loadIcon(String path) {
    return iconCache.computeIfAbsent(
        path,
        _ -> {
          var url = IconsManager.class.getClassLoader().getResource(path);
          if (url == null) throw new IllegalArgumentException("Missing icon: " + path);
          return new ImageIcon(url);
        });
  }

  /**
   * Get the icon for the player character (Chap) facing a specific {@link Direction}.
   *
   * @param dir the direction Chap is facing
   * @param frame The animation frame index (e.g., 1 or 2).
   * @return an {@link ImageIcon} representing Chap in the specified direction
   * @throws IllegalArgumentException if {@code dir} is null or the corresponding icon is missing
   */
  public static ImageIcon getChapIcon(Direction dir, int frame) {
    return loadIcon("renderer/icons/chap_" + dir.name().toLowerCase() + "_" + frame + ".png");
  }

  /**
   * Returns Chap's static icon (frame 1) for a given direction.
   *
   * @param dir The direction Chap is facing.
   * @return The {@link ImageIcon} representing Chap.
   */
  public ImageIcon getChapIcon(Direction dir) {
    return getChapIcon(dir, 1);
  }

  /**
   * Retrieves the icon for the spider enemy.
   *
   * @param dir The direction the spider is facing.
   * @param frame The animation frame index.
   * @return The {@link ImageIcon} for the spider}
   */
  public static ImageIcon getSpiderIcon(Direction dir, int frame) {
    return loadIcon("renderer/icons/spider_" + dir.name().toLowerCase() + "_" + frame + ".png");
  }

  /**
   * Returns the default spider icon (frame 1) for a given direction.
   *
   * @param dir The direction the spider is facing.
   * @return The {@link ImageIcon} for the spider}
   */
  public ImageIcon getSpiderIcon(Direction dir) {
    return getSpiderIcon(dir, 1);
  }

  /**
   * Get the icon corresponding to a given {@link Tile}.
   *
   * <p>Supports different types of tiles including walls, empty spaces, treasures, exit doors, info
   * tiles, exit locks, lava, keys, and locked doors. Color-specific tiles (keys and locked doors)
   * automatically select the correct color variant icon.
   *
   * @param tile the tile to fetch an icon for
   * @return an {@link ImageIcon} representing that tile
   * @throws IllegalArgumentException if {@code tile} is null or an unexpected tile type is
   *     encountered.
   */
  public static ImageIcon getIcon(Tile tile) {
    return switch (tile) {
      case WallTile _ -> loadIcon("renderer/icons/wall.png");
      case EmptyTile _ -> loadIcon("renderer/icons/empty.png");
      case TreasureTile _ -> loadIcon("renderer/icons/treasure.png");
      case ExitTile _ -> loadIcon("renderer/icons/exit.png");
      case InfoTile _ -> loadIcon("renderer/icons/info.png");
      case ExitLockTile _ -> loadIcon("renderer/icons/exit_lock.png");
      case LavaTile _ -> loadIcon("renderer/icons/lava.png");
      case KeyTile k -> loadIcon("renderer/icons/key_" + k.key().name().toLowerCase() + ".png");
      case TeleportTile _ -> loadIcon("renderer/icons/teleport.png");
      case LockedDoorTile l ->
          loadIcon("renderer/icons/doorlock_" + l.key().name().toLowerCase() + ".png");
    };
  }
}
