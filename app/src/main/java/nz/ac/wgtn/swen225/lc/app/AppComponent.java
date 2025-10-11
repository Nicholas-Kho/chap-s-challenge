package nz.ac.wgtn.swen225.lc.app;

import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JComponent;

/**
 * A functional interface representing a drawable component.
 *
 * <p>Implementations of this interface define custom painting logic via the {@link
 * #paint(Graphics)} method. An {@code AppComponent} can also be wrapped as a {@link JComponent} for
 * integration into Swing GUI layouts.
 *
 * <p>Typical usage:
 *
 * <pre>{@code
 * AppComponent comp = g -> {
 *     g.setColor(Color.RED);
 *     g.fillRect(0, 0, 100, 100);
 * };
 * JComponent swingComp = comp.get(new Dimension(100, 100), 10, 10);
 * }</pre>
 *
 * @author Piper Inns Hall
 */
@FunctionalInterface
public interface AppComponent {

  /**
   * Paints this component using the given graphics context.
   *
   * @param g the {@link Graphics} context used for drawing
   * @see Graphics
   * @author Piper Inns Hall
   */
  void paint(Graphics g);

  /**
   * Wraps this {@code AppComponent} as a {@link JComponent} with the specified size and location.
   *
   * <p>The returned component delegates all painting to this {@code AppComponent} and immediately
   * applies the provided width, height, and location coordinates.
   *
   * @param size the {@link Dimension} specifying width and height
   * @param x the x-coordinate of the component within its container
   * @param y the y-coordinate of the component within its container
   * @return a {@link JComponent} that delegates painting to this {@code AppComponent}
   * @see JComponent
   * @see #paint(Graphics)
   * @author Piper Inns Hall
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
