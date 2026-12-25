package JSwing;

import javax.swing.JLabel;

public class Display extends JLabel {
    // Construction
    public Display( int w, int h ){
        super();
        setOpaque(false);
        setBounds( 0, 0, w, h );
    }
}
