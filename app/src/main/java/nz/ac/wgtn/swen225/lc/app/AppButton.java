package nz.ac.wgtn.swen225.lc.app;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

/**
 * A custom application button that supports hover effects and automatic scaling for both
 * image-based and text-based buttons.
 *
 * <p>This class extends {@link JLabel} and provides convenience constructors for:
 *
 * <ul>
 *   <li>Image-based buttons with separate normal and hover icons
 *   <li>Text-based buttons with configurable font, text color, and hover color
 * </ul>
 *
 * <p>Buttons automatically handle mouse hover events and execute an assigned {@link Runnable} when
 * clicked.
 *
 * @see JLabel
 * @author Piper Inns Hall
 */
public class AppButton extends JLabel {

  /** Used to add slight right padding for text-based buttons. */
  private static final int TEXT_PAD = 20;

  /**
   * Creates an image-based button scaled to the specified target width.
   *
   * <p>The button automatically scales the icon to maintain aspect ratio, and swaps between the
   * normal and hover icons when the mouse enters or exits the button.
   *
   * @param normal the {@link Icons} to use for the normal button state (cannot be null)
   * @param hover the {@link Icons} to use for the hover state (if null, {@code normal} is used)
   * @param targetWidth the desired width of the button (height is scaled proportionally)
   * @param x the X position of the button
   * @param y the Y position of the button
   * @param onClick the {@link Runnable} to execute when the button is clicked (can be null)
   * @throws AssertionError if {@code normal} is null or {@code targetWidth} is non-positive
   * @see Icons
   * @author Piper Inns Hall
   */
  public AppButton(
      final Icons normal,
      final Icons hover,
      final int targetWidth,
      final int x,
      final int y,
      final Runnable onClick) {

    assert normal != null : "normal icon cannot be null";
    assert targetWidth > 0 : "target width must be positive";

    int w = targetWidth;
    int h = targetWidth * normal.icon.getIconHeight() / normal.icon.getIconWidth();

    ImageIcon normalIcon = normal.scaled(w, h);
    ImageIcon hoverIcon = (hover != null ? hover : normal).scaled(w, h);

    setIcon(normalIcon);
    setBounds(x, y, w, h);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseEntered(MouseEvent e) {
            setIcon(hoverIcon);
          }

          @Override
          public void mouseExited(MouseEvent e) {
            setIcon(normalIcon);
          }

          @Override
          public void mouseClicked(MouseEvent e) {
            if (onClick != null) {
              onClick.run();
            }
          }
        });
  }

  /**
   * Creates a text-based button with automatic sizing and hover color effect.
   *
   * <p>The width of the button is calculated from the text bounds and font, with a small padding
   * added. Hovering changes the text color, and clicking executes the provided {@link Runnable}.
   *
   * @param text the text displayed on the button (cannot be null or empty)
   * @param font the {@link Font} to render the text
   * @param normal the text color in the normal state
   * @param hover the text color when hovered
   * @param x the X position of the button
   * @param y the Y position of the button
   * @param onClick the {@link Runnable} to execute when the button is clicked (can be null)
   * @throws AssertionError if {@code text} is null or empty
   * @see Font
   * @see Color
   * @author Piper Inns Hall
   */
  public AppButton(
      final String text,
      final Font font,
      final Color normal,
      final Color hover,
      final int x,
      final int y,
      final Runnable onClick) {

    assert text != null && !text.isEmpty() : "text cannot be null or empty";

    setText(text);
    setFont(font);

    FontRenderContext frc = new FontRenderContext(null, true, true);
    int w = (int) Math.ceil(font.getStringBounds(text, frc).getWidth());
    int h = (int) Math.ceil(font.getStringBounds(text, frc).getHeight());

    setPreferredSize(new java.awt.Dimension(w, h));
    setBounds(x, y, w + TEXT_PAD, h);

    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    setForeground(normal);

    addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseEntered(MouseEvent e) {
            setForeground(hover);
          }

          @Override
          public void mouseExited(MouseEvent e) {
            setForeground(normal);
          }

          @Override
          public void mouseClicked(MouseEvent e) {
            if (onClick != null) {
              onClick.run();
            }
          }
        });
  }
}
