package JSwing;

import java.awt.Color;
import javax.swing.JFrame;

public class GameWindow extends JFrame {

  public Display display;

  public GameWindow( int x, int y ) {
    System.out.println("Initializing GameWindow");
    setTitle("DinoSonic");
    setSize(x, y);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    getContentPane().setBackground(new Color(247, 247, 247));
    setLayout(null);

    setResizable(true);
    setFocusable(true);

    setLocationRelativeTo(null);

    // Display
    display = new Display( x, y );
    this.add(display);
  }

} // </GameWindow>
// </>