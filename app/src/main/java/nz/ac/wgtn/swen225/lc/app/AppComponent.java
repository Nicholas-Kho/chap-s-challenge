package nz.ac.wgtn.swen225.lc.app;

import java.awt.Dimension;
import java.awt.Graphics;
import java.util.function.Function;
import javax.swing.JComponent;

@FunctionalInterface
public interface AppComponent {
  void paint(Graphics g);

  default JComponent toComponent(Function<JComponent, Dimension> sizeProvider) {
    return new JComponent() {
      @Override
      protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        AppComponent.this.paint(g);
      }

      @Override
      public Dimension getPreferredSize() {
        return sizeProvider.apply(this);
      }
    };
  }
}
