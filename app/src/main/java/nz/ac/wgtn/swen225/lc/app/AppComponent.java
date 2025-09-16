package nz.ac.wgtn.swen225.lc.app;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JComponent;

/**
 * A functional interface representing a drawable component.
 *
 * <p>This interface allows any lambda or class implementing it to define custom painting logic for
 * a component, and then wrap itself as a {@link JComponent} with size and optional location
 * applied.
 *
 * @author Piper Inns Hall
 */
@FunctionalInterface
public interface AppComponent {

  /**
   * Paints this component using the given graphics context.
   *
   * @param g the graphics context
   */
  void paint(Graphics g);

  /**
   * Wraps this AppComponent as a {@link JComponent} with the given size and location.
   *
   * <p>The returned component delegates painting to this AppComponent and immediately applies the
   * specified {@code size} and {@code x}/{@code y} location.
   *
   * @param size the width and height of the component
   * @param x the x-coordinate of the component
   * @param y the y-coordinate of the component
   * @return a {@code JComponent} that delegates painting to this AppComponent
   */
  default JComponent get(Dimension size, int x, int y) {
    JComponent comp =
        new JComponent() {
          @Override
          protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            AppComponent.this.paint(g);
          }
        };
    comp.setSize(size);
    comp.setLocation(x, y);
    return comp;
  }
}
