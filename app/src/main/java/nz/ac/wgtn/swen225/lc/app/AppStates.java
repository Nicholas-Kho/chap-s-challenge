package nz.ac.wgtn.swen225.lc.app;

import java.awt.*;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.font.FontRenderContext;
import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.swing.*;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import nz.ac.wgtn.swen225.lc.domain.Direction;
import nz.ac.wgtn.swen225.lc.persistency.GsonMazeLoader;

/**
 * Enumeration representing the different states/screens of the application.
 *
 * <p>Each enum constant provides an {@link AppState} instance defining the behavior, layout, and UI
 * components for that state. States handle setup, cleanup, and transitions between different
 * screens such as gameplay, pause, menu, victory, game over, options, loading, extras, replay,
 * help, and about.
 *
 * <p>This enum includes utility methods for scaling dimensions, measuring text, and creating UI
 * panels such as key assignment or pause key display.
 *
 * @author Piper Inns Hall
 */
public enum AppStates {

  /**
   * Gameplay state: main game screen where the player controls Chap and interacts with the maze,
   * timer, and treasures.
   */
  GAME(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;
        final int panelW = 800;

        final JLabel bg = new JLabel(Icons.PLAIN_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        if (m.state() == null) m.state(new GameplayState(m, m.level()));

        GameplayState state = m.state();
        state.panel().setSize(panelW, panelW);
        state.panel().setLocation(w / 2 - panelW / 2, h / 2 - panelW / 2);

        Timer tickTimer = new Timer(130, _ -> state.tick());

        Runnable none = () -> state.controller().model().setDirection(Direction.NONE);

        // Use movement keys from manager
        KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(m.movementKeys().get(Direction.UP), () -> state.move(Direction.UP), none);
                setAction(
                    m.movementKeys().get(Direction.DOWN), () -> state.move(Direction.DOWN), none);
                setAction(
                    m.movementKeys().get(Direction.LEFT), () -> state.move(Direction.LEFT), none);
                setAction(
                    m.movementKeys().get(Direction.RIGHT), () -> state.move(Direction.RIGHT), none);
                setAction(KeyEvent.VK_SPACE, m::toPause, () -> {});
              }
            };

        KeyStrokes ctrlKeys =
            new KeyStrokes() {
              {
                setAction(
                    KeyEvent.VK_S,
                    KeyEvent.CTRL_DOWN_MASK,
                    () -> {
                      GsonMazeLoader.saveGame(
                          state.controller().state(), state.timeRemaining(), m.level());
                      m.panel().dispose();
                    },
                    () -> {});
              }
            };

        return m.enter(
            () -> {
              m.panel().add(state.timerLabel());
              m.panel().add(state.treasuresCollectedLabel());
              m.panel().add(state.treasuresLeftLabel());
              m.panel().add(state.panel());
              m.panel().add(bg);
              state.timer().start();
              tickTimer.start();
              m.panel().addKeyListener(keys);
              m.panel().addKeyListener(ctrlKeys);
              m.panel().setFocusable(true);
              m.panel().requestFocusInWindow();
            },
            () -> {
              m.panel().remove(state.timerLabel());
              m.panel().remove(state.treasuresCollectedLabel());
              m.panel().remove(state.treasuresLeftLabel());
              m.panel().remove(state.panel());
              m.panel().remove(bg);
              state.timer().stop();
              tickTimer.stop();
              m.panel().removeKeyListener(keys);
              m.panel().removeKeyListener(ctrlKeys);
            });
      }),

  /** Pause state: overlays pause menu, displays title, buttons, and key mapping for the player. */
  PAUSE(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;
        final int tPadX = scale(w, AppConstants.TITLE_PAD_SCALE);
        final int tPadY = scale(h, AppConstants.TITLE_PAD_SCALE);
        final int bPadX = scale(w, AppConstants.PAUSE_BUTTON_PAD_SCALE);
        final int bPadY = scale(h, AppConstants.PAUSE_BUTTON_PAD_SCALE);

        final JLabel bg = new JLabel(Icons.PAUSE_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final String titleText = "Paused";
        final Font titleFont =
            Fonts.FONDAMENTO_REGULAR.sized(scale(h, AppConstants.PAUSE_TITLE_FONT_SCALE));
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
                new ButtonInfo("Save", m.panel()::dispose),
                new ButtonInfo("Load", m::toLoad),
                new ButtonInfo("Options", m::toOptions),
                new ButtonInfo("Extras", m::toReplay),
                new ButtonInfo("About", m::toAbout),
                new ButtonInfo("Help", m::toHelp),
                new ButtonInfo("Menu", m::toMenu),
                new ButtonInfo("Quit", m.panel()::dispose));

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

        // Return button at bottom-left with consistent padding
        final int returnPadX = 30;
        final int returnPadY = 40;
        AppButton bReturn = new AppButton("Return", bF, bC, bHovC, 0, 0, m::toMenu);
        bReturn.setLocation(returnPadX, h - returnPadY - bReturn.getHeight());

        JPanel keyDisplayPanel = createPauseKeyDisplayPanel(m.movementKeys());

        int panelWidth = keyDisplayPanel.getPreferredSize().width;
        int panelHeight = keyDisplayPanel.getPreferredSize().height;

        // Vertical centering stays the same
        int centerY = h / 2 - panelHeight / 2;

        // Horizontal: start from center, shift a bit to the right
        int horizontalPad = 220; // adjust this to taste
        int newX = w / 2 - panelWidth / 2 + horizontalPad;

        keyDisplayPanel.setBounds(newX, centerY, panelWidth, panelHeight);

        KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(KeyEvent.VK_ESCAPE, () -> m.toLevel("level1"), () -> {});
              }
            };

        return m.enter(
            () -> {
              buttons.forEach(m.panel()::add);
              m.panel().add(bReturn);
              m.panel().add(title);
              m.panel().add(keyDisplayPanel);
              m.panel().add(bg);
              m.panel().addKeyListener(keys);
              SwingUtilities.invokeLater(m.panel()::requestFocusInWindow);
            },
            () -> {
              buttons.forEach(m.panel()::remove);
              m.panel().remove(bReturn);
              m.panel().remove(title);
              m.panel().remove(keyDisplayPanel);
              m.panel().remove(bg);
              m.panel().removeKeyListener(keys);
            });
      }),

  /**
   * Victory state: displays a "YOU WIN!" message and a button to continue or return to the menu.
   */
  VICTORY(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.PLAIN_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final String winText = "YOU WIN!";
        final Font winFont =
            Fonts.FONDAMENTO_REGULAR.sized(scale(h, AppConstants.PAUSE_TITLE_FONT_SCALE));
        final AppComponent winPaint =
            g -> {
              g.setFont(winFont);
              g.setColor(Color.GREEN);
              g.drawString(winText, 0, g.getFontMetrics().getAscent());
            };
        final Dimension winDm = textDimension(winText, winFont);
        final int winX = w / 2 - winDm.width / 2;
        final int winY = h / 3;
        final JComponent winComp = winPaint.get(winDm, winX, winY);

        Font bF = Fonts.FONDAMENTO_REGULAR.sized(40);
        Color bC = Color.WHITE;
        Color bHovC = Color.GREEN;
        AppButton bNext = new AppButton("Next", bF, bC, bHovC, 0, 0, m::toMenu);

        int buttonX = w / 2 - bNext.getWidth() / 2;
        int buttonY = winY + winDm.height + scale(h, 0.02);
        bNext.setLocation(buttonX, buttonY);

        return m.enter(
            () -> {
              m.panel().add(winComp);
              m.panel().add(bNext);
              m.panel().add(bg);
              m.panel().setFocusable(true);
              m.panel().requestFocusInWindow();
            },
            () -> {
              m.panel().remove(winComp);
              m.panel().remove(bNext);
              m.panel().remove(bg);
            });
      }),

  /** Game Over state: displays a "YOU FAILED" message and a button to return to the menu. */
  GAME_OVER(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.PLAIN_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final String failText = "YOU FAILED";
        final Font failFont =
            Fonts.FONDAMENTO_REGULAR.sized(scale(h, AppConstants.PAUSE_TITLE_FONT_SCALE));
        final AppComponent failPaint =
            g -> {
              g.setFont(failFont);
              g.setColor(Color.RED);
              g.drawString(failText, 0, g.getFontMetrics().getAscent());
            };
        final Dimension failDm = textDimension(failText, failFont);

        final int failX = w / 2 - failDm.width / 2;
        final int failY = h / 3;

        final JComponent failComp = failPaint.get(failDm, failX, failY);

        Font bF = Fonts.FONDAMENTO_REGULAR.sized(40);
        Color bC = Color.WHITE;
        Color bHovC = Color.RED;
        AppButton bMenu = new AppButton("Menu", bF, bC, bHovC, 0, 0, m::toMenu);

        int buttonX = w / 2 - bMenu.getWidth() / 2;
        int buttonY = failY + failDm.height + scale(h, 0.02);
        bMenu.setLocation(buttonX, buttonY);

        return m.enter(
            () -> {
              m.panel().add(failComp);
              m.panel().add(bMenu);
              m.panel().add(bg);
              m.panel().setFocusable(true);
              m.panel().requestFocusInWindow();
            },
            () -> {
              m.panel().remove(failComp);
              m.panel().remove(bMenu);
              m.panel().remove(bg);
            });
      }),

  /** Load state: allows the player to select a saved game file and load it. */
  LOAD(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JFileChooser fc = new JFileChooser(new File("saves"));
        fc.setBounds(0, 0, w, h);
        fc.addActionListener(
            e -> {
              String command = e.getActionCommand();
              if (JFileChooser.APPROVE_SELECTION.equals(command)) {
                var file = fc.getSelectedFile();
                if (file != null) {
                  System.out.println("File chosen: " + file.getAbsolutePath());

                  // Load the saved game
                  try {
                    GsonMazeLoader.LoadValues loadedData =
                        GsonMazeLoader.loadSavedGame(file.getName());

                    // Create a new GameplayState with the loaded data
                    GameplayState loadedState =
                        new GameplayState(
                            m,
                            loadedData.g(), // loaded GameState
                            loadedData.time(), // remaining time
                            loadedData.LevelId() // level ID
                            );

                    // Set the state in the manager
                    m.state(loadedState);

                    // Transition to the GAME state
                    m.toLevel(loadedData.LevelId());

                  } catch (Exception ex) {
                    System.err.println("Error loading saved game: " + ex.getMessage());
                    ex.printStackTrace();
                    m.toMenu();
                  }
                }
              } else if (JFileChooser.CANCEL_SELECTION.equals(command)) {
                System.out.println("User canceled file selection");
                m.toMenu();
              }
            });

        return m.enter(
            () -> {
              m.panel().add(fc);
            },
            () -> {
              m.panel().removeAll();
            });
      }),

  /** Options state: allows the player to view and modify movement key assignments. */
  OPTIONS(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // Get movement keys from manager
        Map<Direction, Integer> movementKeys = m.movementKeys();

        // Key assignment panel (styled)
        JPanel keyPanel = createStyledKeyAssignPanel(movementKeys);
        keyPanel.setOpaque(false);

        // Center the key panel
        int panelWidth = 400;
        int panelHeight = 300;
        keyPanel.setBounds(
            w / 2 - panelWidth / 2, h / 2 - panelHeight / 2, panelWidth, panelHeight);

        final int returnPadX = 30;
        final int returnPadY = 40;
        Font bF = Fonts.FONDAMENTO_REGULAR.sized(40);
        Color bC = Color.WHITE;
        Color bHovC = Color.RED;
        AppButton bReturn = new AppButton("Return", bF, bC, bHovC, 0, 0, m::toMenu);
        bReturn.setLocation(returnPadX, h - returnPadY - bReturn.getHeight());

        return m.enter(
            () -> {
              m.panel().add(keyPanel);
              m.panel().add(bReturn);
              m.panel().add(bg);
              m.panel().setFocusable(true);
              m.panel().requestFocusInWindow();
            },
            () -> {
              m.panel().remove(keyPanel);
              m.panel().remove(bReturn);
              m.panel().remove(bg);
            });
      }),

  /** Extras state: allows the player to select replay files to view. */
  EXTRAS(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;

        final JFileChooser fc = new JFileChooser(new File("replays"));
        fc.setBounds(0, 0, w, h);
        fc.addActionListener(
            e -> {
              String command = e.getActionCommand();
              if (JFileChooser.APPROVE_SELECTION.equals(command)) {
                var file = fc.getSelectedFile();
                if (file != null) {
                  System.out.println("Replay file chosen: " + file.getAbsolutePath());
                  m.replayFilePath(file.getAbsolutePath()); // Store the path
                  m.toReplay();
                }
              } else if (JFileChooser.CANCEL_SELECTION.equals(command)) {
                System.out.println("User canceled file selection");
                m.toMenu();
              }
            });

        return m.enter(
            () -> {
              m.panel().add(fc);
            },
            () -> {
              m.panel().remove(fc);
            });
      }),

  /**
   * Replay state: replays a saved game, with controls to step through, start/stop, or adjust speed.
   */
  REPLAY(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;
        final int panelW = 800;

        final JLabel bg = new JLabel(Icons.PLAIN_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        String replayFilePath = m.replayFilePath();

        ReplayState state = new ReplayState(m, replayFilePath);
        state.panel().setSize(panelW, panelW);
        state.panel().setLocation(w / 2 - panelW / 2, h / 2 - panelW / 2);

        // Button layout
        int bPadX = 20;
        int bPadY = 20;
        int x = bPadX;
        int y = bPadY;

        Color bC = Color.WHITE;
        Color bHovC = Color.RED;
        Font bF = Fonts.FONDAMENTO_REGULAR.sized(40);

        record ButtonInfo(String s, Runnable run) {}

        List<ButtonInfo> bInfo =
            List.of(
                new ButtonInfo(
                    "PREV",
                    () -> {
                      state.stopAuto();
                      state.playPrevFrame();
                    }),
                new ButtonInfo(
                    "NEXT",
                    () -> {
                      state.stopAuto();
                      state.playNextFrame();
                    }),
                new ButtonInfo("START", state::startAuto),
                new ButtonInfo("STOP", state::stopAuto),
                new ButtonInfo("REVERSE", state::startAutoReverse),
                new ButtonInfo("SPEED UP", state::increaseSpeed),
                new ButtonInfo("SLOW DOWN", state::decreaseSpeed));

        AtomicInteger bY = new AtomicInteger(y);
        List<AppButton> buttons =
            bInfo.stream()
                .map(
                    i -> {
                      AppButton b = new AppButton(i.s, bF, bC, bHovC, x, bY.get(), i.run);
                      bY.addAndGet(b.getHeight() + 10); // Stack vertically with spacing
                      return b;
                    })
                .toList();

        // Return button at bottom-left with consistent padding
        final int returnPadX = 30;
        final int returnPadY = 40;

        Runnable r =
            () -> {
              state.stopAuto();
              m.toMenu();
            };

        AppButton bReturn = new AppButton("Return", bF, bC, bHovC, 0, 0, r);
        bReturn.setLocation(returnPadX, h - returnPadY - bReturn.getHeight());

        KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(KeyEvent.VK_ESCAPE, m::toMenu, () -> {});
              }
            };

        return m.enter(
            () -> {
              m.panel().add(state.panel());
              m.panel().add(state.tickLabel());
              buttons.forEach(m.panel()::add);
              m.panel().add(bReturn);
              m.panel().add(bg);
              m.panel().setFocusable(true);
              m.panel().requestFocusInWindow();
              m.panel().addKeyListener(keys);
            },
            () -> {
              buttons.forEach(m.panel()::remove);
              m.panel().remove(bReturn);
              m.panel().remove(state.tickLabel());
              m.panel().remove(state.panel());
              m.panel().remove(bg);
              m.panel().removeKeyListener(keys);
            });
      }),

  /** About state: displays information about the game, team, and credits. */
  ABOUT(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;
        final int padX = scale(w, AppConstants.TITLE_PAD_SCALE);
        final int padY = scale(h, AppConstants.TITLE_PAD_SCALE);

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        // About page text (team + description)
        List<String> aboutText =
            List.of(
                "Chip or Treat!",
                "",
                "A creative reimagining of Chip’s Challenge.",
                "explore mazes, collect treasures,",
                "and solve puzzles to reach the exit before time runs out!",
                "",
                "Developed by:",
                "Domain - Daniel",
                "App - Piper",
                "Renderer - Laurie",
                "Persistency - Dave",
                "Recorder - Nick",
                "Fuzz - Anjola",
                "",
                "Victoria University of Wellington — SWEN225, 2025");

        // Slightly smaller font than Help
        final Font aboutFont = Fonts.FONDAMENTO_REGULAR.sized(scale(h, 0.04));
        final AppComponent aboutPaint =
            g -> {
              g.setFont(aboutFont);
              g.setColor(Color.WHITE);
              AtomicInteger y = new AtomicInteger(0);
              aboutText.forEach(
                  line -> {
                    g.drawString(line, 0, y.get() + g.getFontMetrics().getAscent() + padY);
                    y.addAndGet(g.getFontMetrics().getHeight());
                  });
            };

        // Compute text height
        int totalTextHeight =
            aboutText.stream()
                .mapToInt(
                    line ->
                        (int)
                            aboutFont
                                .getLineMetrics(line, new FontRenderContext(null, true, true))
                                .getHeight())
                .sum();

        Dimension dm = new Dimension(w - 2 * padX, totalTextHeight);
        final JComponent aboutComp =
            aboutPaint.get(dm, padX, padY + (h - 2 * padY - totalTextHeight) / 2);

        Color bC = Color.WHITE;
        Color bHovC = Color.RED;
        Font bF = Fonts.FONDAMENTO_REGULAR.sized(40);

        // Return button at bottom-left with consistent padding
        final int returnPadX = 30;
        final int returnPadY = 40;
        AppButton bReturn = new AppButton("Return", bF, bC, bHovC, 0, 0, m::toMenu);
        bReturn.setLocation(returnPadX, h - returnPadY - bReturn.getHeight());

        KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(KeyEvent.VK_ESCAPE, m::toMenu, () -> {});
              }
            };

        return m.enter(
            () -> {
              m.panel().add(aboutComp);
              m.panel().add(bReturn);
              m.panel().add(bg);
              m.panel().addKeyListener(keys);
              SwingUtilities.invokeLater(m.panel()::requestFocusInWindow);
            },
            () -> {
              m.panel().remove(aboutComp);
              m.panel().remove(bReturn);
              m.panel().remove(bg);
              m.panel().removeKeyListener(keys);
            });
      }),

  /** Help state: displays a list of game controls and shortcuts. */
  HELP(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;
        final int padX = scale(w, AppConstants.TITLE_PAD_SCALE);
        final int padY = scale(h, AppConstants.TITLE_PAD_SCALE);

        final JLabel bg = new JLabel(Icons.MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        List<String> helpText =
            List.of(
                "SPACE: Pause game",
                "ESC: Resume game from pause",
                "CTRL-S: Save game",
                "CTRL-R: Resume saved game",
                "CTRL-1: Start new game at level 1",
                "CTRL-2: Start new game at level 2",
                "CTRL-X: Exit game without saving",
                "CTRL-H: Return to the main menu");

        final Font helpFont = Fonts.FONDAMENTO_REGULAR.sized(scale(h, 0.05));
        final AppComponent helpPaint =
            g -> {
              g.setFont(helpFont);
              g.setColor(Color.WHITE);
              AtomicInteger y = new AtomicInteger(0);
              helpText.forEach(
                  line -> {
                    g.drawString(line, 0, y.get() + g.getFontMetrics().getAscent());
                    y.addAndGet(g.getFontMetrics().getHeight());
                  });
            };
        // Compute total text height (convert float → int)
        int totalTextHeight =
            helpText.stream()
                .mapToInt(
                    line ->
                        (int)
                            helpFont
                                .getLineMetrics(line, new FontRenderContext(null, true, true))
                                .getHeight())
                .sum();

        // Set component height to total height, and position it with vertical offset
        Dimension dm = new Dimension(w - 2 * padX, totalTextHeight);
        final JComponent helpComp =
            helpPaint.get(dm, padX, padY + (h - 2 * padY - totalTextHeight) / 2);

        Color bC = Color.WHITE;
        Color bHovC = Color.RED;
        Font bF = Fonts.FONDAMENTO_REGULAR.sized(40);

        // Return button at bottom-left with consistent padding
        final int returnPadX = 30;
        final int returnPadY = 40;
        AppButton bReturn = new AppButton("Return", bF, bC, bHovC, 0, 0, m::toMenu);
        bReturn.setLocation(returnPadX, h - returnPadY - bReturn.getHeight());

        KeyStrokes keys =
            new KeyStrokes() {
              {
                setAction(KeyEvent.VK_ESCAPE, m::toMenu, () -> {});
              }
            };

        return m.enter(
            () -> {
              m.panel().add(helpComp);
              m.panel().add(bReturn);
              m.panel().add(bg);
              m.panel().addKeyListener(keys);
              SwingUtilities.invokeLater(m.panel()::requestFocusInWindow);
            },
            () -> {
              m.panel().remove(helpComp);
              m.panel().remove(bReturn);
              m.panel().remove(bg);
              m.panel().removeKeyListener(keys);
            });
      }),

  /**
   * Menu state: main menu displaying game title, buttons for starting, loading, options, extras,
   * about, help, and quitting.
   */
  MENU(
      m -> {
        final int w = AppPanel.SIZE.width;
        final int h = AppPanel.SIZE.height;
        final int tPadX = scale(w, AppConstants.TITLE_PAD_SCALE);
        final int tPadY = scale(h, AppConstants.TITLE_PAD_SCALE);
        final int bPadX = scale(w, AppConstants.MAIN_BUTTON_PAD_SCALE);
        final int bPadY = scale(h, AppConstants.MAIN_BUTTON_PAD_SCALE);
        final int bW = scale(w, AppConstants.MAIN_BUTTON_WIDTH_SCALE);

        m.state(null);

        final JLabel bg = new JLabel(Icons.MAIN_MENU_BACKGROUND.scaled(w, h));
        bg.setBounds(0, 0, w, h);

        final String titleText = "Chip or Treat!";
        final Font titleFont =
            Fonts.FONDAMENTO_REGULAR.sized(scale(h, AppConstants.MAIN_TITLE_FONT_SCALE));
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
                new ButtonInfo(Icons.START, Icons.START_HOVER, () -> m.toLevel("level1")),
                new ButtonInfo(Icons.LOAD, Icons.LOAD_HOVER, m::toLoad),
                new ButtonInfo(Icons.OPTIONS, Icons.OPTIONS_HOVER, m::toOptions),
                new ButtonInfo(Icons.EXTRAS, Icons.EXTRAS_HOVER, m::toExtras),
                new ButtonInfo(Icons.ABOUT, Icons.ABOUT_HOVER, m::toAbout),
                new ButtonInfo(Icons.HELP, Icons.HELP_HOVER, m::toHelp),
                new ButtonInfo(Icons.QUIT, Icons.QUIT_HOVER, m.panel()::dispose));

        AtomicInteger bY = new AtomicInteger(y);
        List<AppButton> buttons =
            bInfo.stream()
                .map(
                    i -> {
                      AppButton b = new AppButton(i.icon, i.hover, bW, x, bY.get(), i.run);
                      bY.addAndGet(b.getHeight());
                      return b;
                    })
                .toList();

        return m.enter(
            () -> {
              buttons.forEach(m.panel()::add);
              m.panel().add(title);
              m.panel().add(bg);
            },
            () -> m.panel().removeAll());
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

  /** Creates a visually styled key assignment panel. */
  private static JPanel createStyledKeyAssignPanel(Map<Direction, Integer> movementKeys) {
    JPanel panel = new JPanel();
    panel.setLayout(new GridBagLayout());
    panel.setOpaque(false);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(10, 10, 10, 10);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.CENTER;

    Font labelFont = Fonts.FONDAMENTO_REGULAR.sized(24);
    Font fieldFont = new Font("Arial", Font.BOLD, 24);

    int row = 0;
    for (Direction dir : Direction.values()) {
      if (dir == Direction.NONE) continue;

      // Label
      JLabel label =
          new JLabel(
              "Move "
                  + dir.name().substring(0, 1).toUpperCase()
                  + dir.name().substring(1).toLowerCase()
                  + ": ");
      label.setFont(labelFont);
      label.setForeground(Color.WHITE);
      gbc.gridx = 0;
      gbc.gridy = row;
      panel.add(label, gbc);

      // Input field
      Integer code = movementKeys.get(dir);
      JTextField field = new JTextField(code != null ? KeyEvent.getKeyText(code) : "", 5);
      field.setFont(fieldFont);
      field.setHorizontalAlignment(JTextField.CENTER);
      field.setEditable(false);
      field.setPreferredSize(new Dimension(120, 40));

      field.addKeyListener(
          new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
              int k = e.getKeyCode();
              if (!movementKeys.containsValue(k)) {
                movementKeys.put(dir, k);
                field.setText(KeyEvent.getKeyText(k));
              }
            }
          });

      gbc.gridx = 1;
      gbc.gridy = row;
      panel.add(field, gbc);

      row++;
    }

    return panel;
  }

  /**
   * Creates a panel showing current movement keys (read-only) for pause menu, larger and stable
   * size.
   */
  private static JPanel createPauseKeyDisplayPanel(Map<Direction, Integer> movementKeys) {
    JPanel panel = new JPanel();
    panel.setLayout(new GridBagLayout());
    panel.setOpaque(false);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(25, 25, 25, 25); // more breathing room
    gbc.anchor = GridBagConstraints.WEST; // left-align text
    gbc.fill = GridBagConstraints.NONE; // respect preferred size
    gbc.weightx = 0;
    gbc.weighty = 0;

    Font labelFont = Fonts.FONDAMENTO_REGULAR.sized(36); // bigger labels
    Font keyFont = new Font("Arial", Font.BOLD, 36); // bigger keys

    int row = 0;
    for (Direction dir : Direction.values()) {
      if (dir == Direction.NONE) continue;

      // Label
      JLabel label =
          new JLabel(
              "Move "
                  + dir.name().substring(0, 1).toUpperCase()
                  + dir.name().substring(1).toLowerCase()
                  + ": ");
      label.setFont(labelFont);
      label.setForeground(Color.WHITE);
      gbc.gridx = 0;
      gbc.gridy = row;
      panel.add(label, gbc);

      // Key display (read-only)
      String keyName =
          movementKeys.containsKey(dir) ? KeyEvent.getKeyText(movementKeys.get(dir)) : "";
      JTextField field = new JTextField(keyName, 5);
      field.setFont(keyFont);
      field.setHorizontalAlignment(JTextField.CENTER);
      field.setEditable(false);
      field.setBackground(new Color(0, 0, 0, 0)); // transparent
      field.setForeground(Color.WHITE);
      field.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3)); // thicker border
      field.setPreferredSize(new Dimension(200, 70));
      field.setMaximumSize(field.getPreferredSize()); // prevent shrinking
      field.setMinimumSize(field.getPreferredSize()); // prevent shrinking

      gbc.gridx = 1;
      gbc.gridy = row;
      panel.add(field, gbc);

      row++;
    }

    // Compute preferred size for centering the panel
    int panelWidth = 0;
    int panelHeight = 0;
    for (Component c : panel.getComponents()) {
      Dimension d = c.getPreferredSize();
      panelWidth = Math.max(panelWidth, d.width);
      panelHeight += d.height + gbc.insets.top + gbc.insets.bottom;
    }
    panel.setPreferredSize(new Dimension(450, panelHeight + 20)); // extra width & height

    return panel;
  }
}
