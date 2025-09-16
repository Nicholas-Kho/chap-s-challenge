package nz.ac.wgtn.swen225.lc.app;

import java.awt.Dimension;
import java.awt.Graphics;
import java.util.function.Function;
import javax.swing.JComponent;

/**
 * A functional interface representing a drawable component. Can be painted on a {@link Graphics}
 * context and converted to a {@link JComponent}.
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
   * Wraps this component as a {@link JComponent} with a preferred size determined by the given
   * {@code sizeProvider}.
   *
   * @param sizeProvider a function that returns the preferred size for the component
   * @return a {@code JComponent} that delegates painting to this AppComponent
   */
  default JComponent toComponent(Function<JComponent, Dimension> size) {
    return new JComponent() {
      @Override
      protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        AppComponent.this.paint(g);
      }

      @Override
      public Dimension getPreferredSize() {
        return size.apply(this);
      }
    };
  }
}
