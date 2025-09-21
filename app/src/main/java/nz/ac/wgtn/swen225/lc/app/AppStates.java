package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyEvent;
import java.awt.font.FontRenderContext;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

public enum AppStates {
  GAME(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.PLAIN_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(KeyEvent.VK_SPACE, panel.stateManager::toPause, () -> {});
                setAction(KeyEvent.VK_LEFT, panel.stateManager::toPause, () -> {});
                setAction(KeyEvent.VK_RIGHT, panel.stateManager::toPause, () -> {});
                setAction(KeyEvent.VK_UP, panel.stateManager::toPause, () -> {});
                setAction(KeyEvent.VK_DOWN, panel.stateManager::toPause, () -> {});
                setAction(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK, panel::dispose, () -> {});
              }
            };

        return panel.stateManager.enter(
            () -> {
              panel.add(bg);
              panel.addKeyListener(keys);
              SwingUtilities.invokeLater(panel::requestFocusInWindow);
            },
            () -> {
              panel.remove(bg);
              panel.removeKeyListener(keys);
            });
      }),

  PAUSE(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;
        final int tPadX = scale(w, AppStateConstants.TITLE_PAD_SCALE);
        final int tPadY = scale(h, AppStateConstants.TITLE_PAD_SCALE);
        final int bPadX = scale(w, AppStateConstants.PAUSE_BUTTON_PAD_SCALE);
        final int bPadY = scale(h, AppStateConstants.PAUSE_BUTTON_PAD_SCALE);

        final JLabel bg = new JLabel(Icons.PAUSE_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final String titleText = "Paused";
        final Font titleFont =
            Fonts.FONDAMENTO_REGULAR.sized(scale(h, AppStateConstants.PAUSE_TITLE_FONT_SCALE));
        final AppComponent titlePaint =
            g -> {
              g.setFont(titleFont);
              g.setColor(Color.RED);
              g.drawString(titleText, 0, g.getFontMetrics().getAscent());
            };
        final Dimension titleDm = textDimension(titleText, titleFont);
        final JComponent title = titlePaint.get(titleDm, tPadX, tPadY);

        int x = bPadX;
        int y = bPadY + titleDm.height;

        Color bC = Color.WHITE;
        Color bHovC = Color.RED;
        Font bF = Fonts.FONDAMENTO_REGULAR.sized(40);

        record ButtonInfo(String s, Runnable run) {}
        List<ButtonInfo> bInfo =
            List.of(
                new ButtonInfo("Save", panel::dispose),
                new ButtonInfo("Load", panel.stateManager::toLoad),
                new ButtonInfo("Options", panel.stateManager::toOptions),
                new ButtonInfo("Extras", panel.stateManager::toReplay),
                new ButtonInfo("About", panel.stateManager::toAbout),
                new ButtonInfo("Help", panel.stateManager::toHelp),
                new ButtonInfo("Menu", panel.stateManager::toMenu),
                new ButtonInfo("Quit", panel::dispose));

        AtomicInteger bY = new AtomicInteger(y);
        List<AppButton> buttons =
            bInfo.stream()
                .map(
                    i -> {
                      AppButton b = new AppButton(i.s, bF, bC, bHovC, x, bY.get(), i.run);
                      bY.addAndGet(b.getHeight());
                      return b;
                    })
                .toList();

        String brT = "Return";
        Dimension dm = textDimension(brT, bF);
        int brH = h - bPadY - dm.height;
        AppButton bReturn = new AppButton(brT, bF, bC, bHovC, x, brH, panel.stateManager::toGame);

        KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(KeyEvent.VK_ESCAPE, panel.stateManager::toGame, () -> {});
                setAction(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK, panel::dispose, () -> {});
              }
            };

        return panel.stateManager.enter(
            () -> {
              buttons.forEach(panel::add);
              panel.add(bReturn);
              panel.add(title);
              panel.add(bg);
              panel.addKeyListener(keys);
              SwingUtilities.invokeLater(panel::requestFocusInWindow);
            },
            () -> {
              panel.removeAll();
              panel.removeKeyListener(keys);
            });
      }),

  VICTORY(panel -> panel.stateManager.enter(() -> {}, () -> {})),
  GAME_OVER(panel -> panel.stateManager.enter(() -> {}, () -> {})),

  LOAD(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.LOAD_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.stateManager.enter(() -> panel.add(bg), () -> panel.removeAll());
      }),

  OPTIONS(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.stateManager.enter(() -> panel.add(bg), () -> panel.removeAll());
      }),

  REPLAY(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.LOAD_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.stateManager.enter(() -> panel.add(bg), () -> panel.removeAll());
      }),

  ABOUT(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.stateManager.enter(() -> panel.add(bg), () -> panel.removeAll());
      }),

  HELP(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.stateManager.enter(() -> panel.add(bg), () -> panel.removeAll());
      }),

  MENU(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;
        final int tPadX = scale(w, AppStateConstants.TITLE_PAD_SCALE);
        final int tPadY = scale(h, AppStateConstants.TITLE_PAD_SCALE);
        final int bPadX = scale(w, AppStateConstants.MAIN_BUTTON_PAD_SCALE);
        final int bPadY = scale(h, AppStateConstants.MAIN_BUTTON_PAD_SCALE);
        final int bW = scale(w, AppStateConstants.MAIN_BUTTON_WIDTH_SCALE);

        final JLabel bg = new JLabel(Icons.MAIN_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final String titleText = "Some Kinda Game";
        final Font titleFont =
            Fonts.FONDAMENTO_REGULAR.sized(scale(h, AppStateConstants.MAIN_TITLE_FONT_SCALE));
        final AppComponent titlePaint =
            g -> {
              g.setFont(titleFont);
              g.setColor(Color.BLACK);
              g.drawString(titleText, 0, g.getFontMetrics().getAscent());
            };
        final Dimension titleDm = textDimension(titleText, titleFont);
        final JComponent title = titlePaint.get(titleDm, w - titleDm.width - tPadX, tPadY);

        int x = w - bW - bPadX;
        int y = bPadY + titleDm.height;

        record ButtonInfo(Icons icon, Icons hover, Runnable run) {}
        List<ButtonInfo> bInfo =
            List.of(
                new ButtonInfo(Icons.START, Icons.START_HOVER, panel.stateManager::toGame),
                new ButtonInfo(Icons.LOAD, Icons.LOAD_HOVER, panel.stateManager::toLoad),
                new ButtonInfo(Icons.OPTIONS, Icons.OPTIONS_HOVER, panel.stateManager::toOptions),
                new ButtonInfo(Icons.EXTRAS, Icons.EXTRAS_HOVER, panel.stateManager::toReplay),
                new ButtonInfo(Icons.ABOUT, Icons.ABOUT_HOVER, panel.stateManager::toAbout),
                new ButtonInfo(Icons.HELP, Icons.HELP_HOVER, panel.stateManager::toHelp),
                new ButtonInfo(Icons.QUIT, Icons.QUIT_HOVER, panel::dispose));

        AtomicInteger newYbY = new AtomicInteger(y);
        List<AppButton> buttons =
            bInfo.stream()
                .map(
                    i -> {
                      AppButton b = new AppButton(i.icon, i.hover, bW, x, newYbY.get(), i.run);
                      newYbY.addAndGet(b.getHeight());
                      return b;
                    })
                .toList();

        return panel.stateManager.enter(
            () -> {
              buttons.forEach(panel::add);
              panel.add(title);
              panel.add(bg);
            },
            () -> panel.removeAll());
      });

  public final AppState state;

  AppStates(AppState state) {
    this.state = state;
  }

  /**
   * Scales a size value by a given factor and rounds it down to the nearest integer.
   *
   * <p>Useful for calculating positions, dimensions, or padding relative to a reference size, such
   * as screen width or height.
   *
   * @param size the base size (e.g., screen width or height)
   * @param factor the scaling factor (e.g., 0.04 for 4% of the base size)
   * @return the scaled size as an integer
   */
  public static int scale(final int size, final double factor) {
    return (int) (size * factor);
  }

  /**
   * Computes the width and height of a given text string with a specific font.
   *
   * <p>This method calculates the exact dimensions that the text would occupy when rendered, using
   * {@link Font#getStringBounds(String, FontRenderContext)} for width and {@link
   * Font#getLineMetrics(String, FontRenderContext)} for height.
   *
   * @param text the text to measure
   * @param font the font used for rendering
   * @return a {@link Dimension} representing the width and height of the rendered text
   */
  private static Dimension textDimension(String text, Font font) {
    FontRenderContext frc = new FontRenderContext(null, true, true);
    int w = (int) Math.ceil(font.getStringBounds(text, frc).getWidth());
    int h = (int) Math.ceil(font.getLineMetrics(text, frc).getHeight());
    return new Dimension(w, h);
  }
}
