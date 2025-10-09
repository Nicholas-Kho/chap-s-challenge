package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * A Swing panel responsible for rendering a 2D grid of {@link Tile} objects along with Chap (the
 * player character).
 *
 * <p>This panel displays a fixed-size viewport centered on chap and updates whenever the game state
 * changes. It also integrates sound detection through {@link SoundEventDetector} to trigger sound
 * effects for game actions.
 *
 * <p>Each visible tile is represented by a {@link JLabel} with a scaled image provided by {@link
 * IconsManager}. Chap's icon is drawn on top of the tile he occupies. The {@link AnimationManager}
 * provides fade and transition effects (such as when doors unlock).
 *
 * @author Laurie Rolfe
 */
public class RendererPanel extends JPanel {

  /** The current Game State */
  private GameState state;

  /** Handles detection and triggering of sound events between states. */
  private final SoundEventDetector soundEventDetector;

  /** Handles fade and visual transition animations for tiles and actors. */
  private final AnimationManager animationManager = new AnimationManager(this::repaint);

  /** Size of the viewport size, used for centering on Chap. */
  private static final int VIEW_SIZE = 9;

  /** Half the viewport size, used for centering on Chap. */
  private static final int HALF_VIEW = VIEW_SIZE / 2;

  private String infoMessage = null;

  private boolean onInfoTile = false;

  /**
   * Constructs a new {@code RendererPanel} for a given {@link GameState}
   *
   * <p>The panel is initially populated with the tile icons and a viewport centered on Chap's
   * starting position. It also starts background music and prepares animation and sound handling
   * utilities.
   *
   * @param state A record representing the current levels state.
   */
  public RendererPanel(GameState state) {
    this.state = state;
    setLayout(new GridLayout(VIEW_SIZE, VIEW_SIZE, 0, 0));
    setDoubleBuffered(true);
    soundEventDetector = new SoundEventDetector(this::onDoorUnlocked);
    renderTiles();
    MusicManager.start("music.wav");
  }

  /**
   * Called when the panel is removed from the Swing hierarchy (e.g., when closing the window).
   * Stops the background music to free system audio resources.
   */
  @Override
  public void removeNotify() {
    super.removeNotify();
    MusicManager.stop();
  }

  /**
   * Callback triggered when a locked door is unlocked. Starts a fade animation from the locked-door
   * icon to the unlocked-door (empty) icon.
   *
   * @param row the row of the door tile
   * @param col the column of the door tile
   * @param fromIcon the locked door icon
   * @param toIcon the unlocked door icon
   */
  private void onDoorUnlocked(int row, int col, ImageIcon fromIcon, ImageIcon toIcon) {
    animationManager.startFade(new Point(col, row), fromIcon, toIcon);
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
                Graphics2D g2 = (Graphics2D) g.create();

                animationManager.paintTile(
                    g2, row, col, finalTileIcon, getWidth(), getHeight(), this);

                Chap currentChap = state.getChap();
                if (currentChap.position().x == col && currentChap.position().y == row) {
                  ImageIcon chapIcon = IconsManager.getChapIcon(state.validDirection());
                  g.drawImage(chapIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
                }

                for (Actor actor : state.actors()) {
                  if (actor instanceof Spider spider) {
                    if (spider.position().x == col && spider.position().y == row) {
                      ImageIcon spiderIcon = IconsManager.getSpiderIcon();
                      g.drawImage(spiderIcon.getImage(), 0, 0, getWidth(), getHeight(), this);
                    }
                  }
                }

                g2.dispose();
              }
            };

        label.setBorder(null);
        add(label);
      }
    }

    revalidate();
    repaint();
  }

  /**
   * Refreshed the viewport to reflect any changes in Chap's position or the tile grid.
   *
   * <p>Triggers sound effects for relevant events, updates the internal state, and re-renders the
   * visible grid and Chap's new position.
   *
   * @param state Set the current state to render
   */
  public void refresh(GameState newState) {
    soundEventDetector.detect(this.state, newState);
    this.state = newState;
    renderTiles();
    updateInfoMessage();
  }

  private void updateInfoMessage() {
    Chap chap = state.getChap();
    List<List<Tile>> tiles = state.maze().tiles();

    Tile currentTile = tiles.get(chap.position().y).get(chap.position().x);

    if (currentTile instanceof InfoTile infoTile) {
      if (!onInfoTile) {
        onInfoTile = true;
        infoMessage = infoTile.info();
      }
    } else {
      onInfoTile = false;
      infoMessage = null;
    }
    repaint();
  }

  @Override
  protected void paintChildren(Graphics g) {
    super.paintChildren(g);

    if (infoMessage != null) {
      Graphics g2 = (Graphics2D) g.create();

      int panelWidth = getWidth();
      int panelHeight = getHeight();

      g2.setColor(new Color(0, 0, 0, 150));
      g2.fillRoundRect(20, panelHeight - 80, panelWidth - 40, 60, 20, 20);

      g2.setColor(Color.RED);
      g2.setFont(getFont().deriveFont(Font.BOLD, 20f));
      FontMetrics fm = g2.getFontMetrics();
      int textWidth = fm.stringWidth(infoMessage);
      g2.drawString(infoMessage, (panelWidth - textWidth) / 2, panelHeight - 40);

      g2.dispose();
    }
  }
}
