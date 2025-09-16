package nz.ac.wgtn.swen225.lc.app;

import java.awt.Cursor;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

/**
 * An application button with hover effect and automatic scaling/positioning.
 *
 * @author Piper Inns Hall
 */
public class AppButton extends JLabel {

  private final ImageIcon normalIcon;
  private final ImageIcon hoverIcon;
  private final Runnable onClick;

  /**
   * Creates a button scaled to a target width.
   *
   * @param normal Icons for normal state
   * @param hover Icons for hover state (if null, normal is used)
   * @param targetWidth Desired width of the button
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

    this.normalIcon = normal.scaled(w, h);
    this.hoverIcon = (hover != null ? hover : normal).scaled(w, h);
    this.onClick = onClick;

    setIcon(this.normalIcon);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    addMouseListener(
        new java.awt.event.MouseAdapter() {
          @Override
          public void mouseEntered(java.awt.event.MouseEvent e) {
            setIcon(AppButton.this.hoverIcon);
          }

          @Override
          public void mouseExited(java.awt.event.MouseEvent e) {
            setIcon(AppButton.this.normalIcon);
          }

          @Override
          public void mouseClicked(java.awt.event.MouseEvent e) {
            if (AppButton.this.onClick != null) {
              AppButton.this.onClick.run();
            }
          }
        });

    setBounds(x, y, w, h);
  }
}
