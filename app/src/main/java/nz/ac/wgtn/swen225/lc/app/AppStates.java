package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyEvent;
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
                setAction(KeyEvent.VK_SPACE, () -> panel.changeState(PAUSE), () -> {});
                setAction(KeyEvent.VK_LEFT, () -> panel.changeState(PAUSE), () -> {});
                setAction(KeyEvent.VK_RIGHT, () -> panel.changeState(PAUSE), () -> {});
                setAction(KeyEvent.VK_UP, () -> panel.changeState(PAUSE), () -> {});
                setAction(KeyEvent.VK_DOWN, () -> panel.changeState(PAUSE), () -> {});
                setAction(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK, panel::dispose, () -> {});
              }
            };

        return panel.state(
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
        final int tPadX = AppPanel.scale(w, AppPanel.TITLE_PAD_SCALE);
        final int tPadY = AppPanel.scale(h, AppPanel.TITLE_PAD_SCALE);
        final int bPadX = AppPanel.scale(w, AppPanel.PAUSE_BUTTON_PAD_SCALE);
        final int bPadY = AppPanel.scale(h, AppPanel.PAUSE_BUTTON_PAD_SCALE);

        final JLabel bg = new JLabel(Icons.PAUSE_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final String titleText = "Paused";
        final Font titleFont =
            Fonts.FONDAMENTO_REGULAR.sized(AppPanel.scale(h, AppPanel.PAUSE_TITLE_FONT_SCALE));
        final AppComponent titlePaint =
            g -> {
              g.setFont(titleFont);
              g.setColor(Color.RED);
              g.drawString(titleText, 0, g.getFontMetrics().getAscent());
            };
        final Dimension titleDm = AppPanel.textDimension(titleText, titleFont);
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
                new ButtonInfo("Load", () -> {}),
                new ButtonInfo("Options", () -> {}),
                new ButtonInfo("Extras", () -> {}),
                new ButtonInfo("About", () -> {}),
                new ButtonInfo("Help", () -> {}),
                new ButtonInfo("Menu", () -> {}),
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
        Dimension dm = AppPanel.textDimension(brT, bF);
        int brH = h - bPadY - dm.height;
        AppButton bReturn =
            new AppButton(brT, bF, bC, bHovC, x, brH, () -> panel.changeState(GAME));

        KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(KeyEvent.VK_ESCAPE, () -> panel.changeState(GAME), () -> {});
                setAction(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK, panel::dispose, () -> {});
              }
            };

        return panel.state(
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

  VICTORY(panel -> panel.state(() -> {}, () -> {})),
  GAME_OVER(panel -> panel.state(() -> {}, () -> {})),

  LOAD(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.LOAD_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.state(() -> panel.add(bg), () -> panel.removeAll());
      }),

  OPTIONS(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.state(() -> panel.add(bg), () -> panel.removeAll());
      }),

  REPLAY(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.LOAD_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.state(() -> panel.add(bg), () -> panel.removeAll());
      }),

  ABOUT(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.state(() -> panel.add(bg), () -> panel.removeAll());
      }),

  HELP(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        return panel.state(() -> panel.add(bg), () -> panel.removeAll());
      }),

  MENU(
      panel -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;
        final int tPadX = AppPanel.scale(w, AppPanel.TITLE_PAD_SCALE);
        final int tPadY = AppPanel.scale(h, AppPanel.TITLE_PAD_SCALE);
        final int bPadX = AppPanel.scale(w, AppPanel.MAIN_BUTTON_PAD_SCALE);
        final int bPadY = AppPanel.scale(h, AppPanel.MAIN_BUTTON_PAD_SCALE);
        final int bW = AppPanel.scale(w, AppPanel.MAIN_BUTTON_WIDTH_SCALE);

        final JLabel bg = new JLabel(Icons.MAIN_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final String titleText = "Some Kinda Game";
        final Font titleFont =
            Fonts.FONDAMENTO_REGULAR.sized(AppPanel.scale(h, AppPanel.MAIN_TITLE_FONT_SCALE));
        final AppComponent titlePaint =
            g -> {
              g.setFont(titleFont);
              g.setColor(Color.BLACK);
              g.drawString(titleText, 0, g.getFontMetrics().getAscent());
            };
        final Dimension titleDm = AppPanel.textDimension(titleText, titleFont);
        final JComponent title = titlePaint.get(titleDm, w - titleDm.width - tPadX, tPadY);

        int x = w - bW - bPadX;
        int y = bPadY + titleDm.height;

        record ButtonInfo(Icons icon, Icons hover, Runnable run) {}
        List<ButtonInfo> bInfo =
            List.of(
                new ButtonInfo(Icons.START, Icons.START_HOVER, () -> panel.changeState(GAME)),
                new ButtonInfo(Icons.LOAD, Icons.LOAD_HOVER, () -> panel.changeState(LOAD)),
                new ButtonInfo(
                    Icons.OPTIONS, Icons.OPTIONS_HOVER, () -> panel.changeState(OPTIONS)),
                new ButtonInfo(Icons.EXTRAS, Icons.EXTRAS_HOVER, () -> panel.changeState(REPLAY)),
                new ButtonInfo(Icons.ABOUT, Icons.ABOUT_HOVER, () -> panel.changeState(ABOUT)),
                new ButtonInfo(Icons.HELP, Icons.HELP_HOVER, () -> panel.changeState(HELP)),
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

        return panel.state(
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
}
