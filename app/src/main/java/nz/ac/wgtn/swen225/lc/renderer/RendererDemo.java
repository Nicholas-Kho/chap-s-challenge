package nz.ac.wgtn.swen225.lc.renderer;

import java.awt.Point;
import java.awt.event.KeyEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import nz.ac.wgtn.swen225.lc.domain.*;

/**
 * This class is for rendering test purposes only.
 *
 * @author Laurie Rolfe
 */
public class RendererDemo {
  public static void main(String[] args) {
    SwingUtilities.invokeLater(
        () -> {
          var grid = DummyMaze.makeMaze();
          Chap chap = new Chap(new Point(4, 4));
          chap.setDirection(Direction.DOWN);
          Maze maze = new Maze(grid);

          RendererPanel panel = new RendererPanel(grid, chap);

          JFrame frame = new JFrame("Renderer Demo");
          frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
          frame.add(panel);
          frame.setSize(800, 800);
          frame.setResizable(false);
          frame.setLocationRelativeTo(null);
          frame.setVisible(true);

          frame.addKeyListener(
              new java.awt.event.KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                  try {
                    switch (e.getKeyCode()) {
                      case KeyEvent.VK_W -> chap.setDirection(Direction.UP);
                      case KeyEvent.VK_S -> chap.setDirection(Direction.DOWN);
                      case KeyEvent.VK_A -> chap.setDirection(Direction.LEFT);
                      case KeyEvent.VK_D -> chap.setDirection(Direction.RIGHT);
                    }
                    maze.moveChap(chap, chap.getDirection());
                    panel.refresh();
                  } catch (IllegalArgumentException ex) {
                    System.out.println("Invalid move: " + ex.getMessage());
                  }
                }
              });
          frame.setFocusable(true);
          frame.requestFocusInWindow();
        });
  }
}
