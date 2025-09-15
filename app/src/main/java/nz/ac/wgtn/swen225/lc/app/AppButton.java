package nz.ac.wgtn.swen225.lc.app;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Objects;
import javax.swing.Icon;
import javax.swing.JLabel;

public class AppButton extends JLabel {
  private final Icon normalIcon;
  private final Icon hoverIcon;
  private final Runnable onClick;

  /**
   * @param normalIcon Icon to display normally
   * @param hoverIcon Icon to display when hovered
   * @param onClick Runnable to run when clicked (can be null)
   */
  public AppButton(Icon normalIcon, Icon hoverIcon, Runnable onClick) {
    super(Objects.requireNonNull(normalIcon));
    this.normalIcon = normalIcon;
    this.hoverIcon = hoverIcon != null ? hoverIcon : normalIcon;
    this.onClick = onClick;

    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    // Mouse listener for hover and click
    addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseEntered(MouseEvent e) {
            setIcon(AppButton.this.hoverIcon);
          }

          @Override
          public void mouseExited(MouseEvent e) {
            setIcon(AppButton.this.normalIcon);
          }

          @Override
          public void mouseClicked(MouseEvent e) {
            if (AppButton.this.onClick != null) {
              AppButton.this.onClick.run();
            }
          }
        });
  }

  /** Convenient method to set the position and size based on the icon */
  public void setPosition(int x, int y) {
    setBounds(x, y, normalIcon.getIconWidth(), normalIcon.getIconHeight());
  }
}
