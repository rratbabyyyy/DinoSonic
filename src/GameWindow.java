

import java.awt.*;
import javax.swing.*;

public class GameWindow extends JFrame {

  public GameWindow( int x, int y ) {
    setTitle("DinoSonic");
    setSize(x, y);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    getContentPane().setBackground(new Color(128, 128, 128));
    setLayout(null);

    setResizable(true);

    setLocationRelativeTo(null);
  }

} // </GameWindow>
// </>