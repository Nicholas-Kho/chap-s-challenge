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
 * An application button with hover effect and automatic scaling/positioning.
 *
 * @author Piper Inns Hall
 */
public class AppButton extends JLabel {

  /* Used to add slight right padding inside text boxes */
  private static final int TEXT_PAD = 20;

  /**
   * Creates an image based button scaled to a target width.
   *
   * @param normal Icons for normal state
   * @param hover Icons for hover state (if null, normal is used)
   * @param targetWidth Desired width of the button
   * @param x X position
   * @param y Y position
   * @param onClick Runnable to run on click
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
   * Creates a text based button scaled
   *
   * @param text Button text
   * @param normal Text color for normal state
   * @param hover Text color for hover state
   * @param targetWidth Desired width of the button
   * @param x X position
   * @param y Y position
   * @param onClick Runnable to run on click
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
