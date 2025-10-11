package nz.ac.wgtn.swen225.lc.app;

/**
 * A utility class containing application-wide constants used for scaling and layout of UI elements
 * such as titles and buttons.
 *
 * <p>All fields are {@code static final}, and the class cannot be instantiated.
 *
 * <p>Constants include scaling factors for:
 *
 * <ul>
 *   <li>Title padding and fonts
 *   <li>Main menu and pause menu button padding and widths
 * </ul>
 *
 * @see AppConstants#TITLE_PAD_SCALE
 * @see AppConstants#MAIN_TITLE_FONT_SCALE
 * @see AppConstants#PAUSE_TITLE_FONT_SCALE
 * @see AppConstants#MAIN_BUTTON_PAD_SCALE
 * @see AppConstants#PAUSE_BUTTON_PAD_SCALE
 * @see AppConstants#MAIN_BUTTON_WIDTH_SCALE
 * @author Piper Inns Hall
 */
public final class AppConstants {

  /** The scaling factor for a title's padding. */
  static final double TITLE_PAD_SCALE = 0.04;

  /** The scaling factor for the main title's font size. */
  static final double MAIN_TITLE_FONT_SCALE = 0.13;

  /** The scaling factor for the pause title's font size. */
  static final double PAUSE_TITLE_FONT_SCALE = 0.07;

  /** The scaling factor for main menu buttons' padding. */
  static final double MAIN_BUTTON_PAD_SCALE = 0.08;

  /** The scaling factor for pause menu buttons' padding. */
  static final double PAUSE_BUTTON_PAD_SCALE = 0.04;

  /** The scaling factor for main menu buttons' width. */
  static final double MAIN_BUTTON_WIDTH_SCALE = 0.23;

  /**
   * Private constructor to prevent instantiation.
   *
   * <p>This class is intended to be used only as a container for constants.
   *
   * @author Piper Inns Hall
   */
  private AppConstants() {}
}
