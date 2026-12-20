

import java.awt.*;
import javax.swing.*;

public class GameWindow extends JFrame {

  public GameWindow( int x, int y ) {
    setTitle("DinoSonic");
    setSize(x, y);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    getContentPane().setBackground(new Color(247, 247, 247));
    setLayout(null);

    setResizable(false);

    setLocationRelativeTo(null);
  }

} // </GameWindow>
// </>