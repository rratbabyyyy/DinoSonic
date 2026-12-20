

/*
Hypothesis:
Making FrameBuffer extend from JLabel and directly be the component contained in GameWindow will be good and stuff.
It cuts out CustomLabel1 as the middleman at least.

*/

import Entities.Entity;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class FrameBuffer extends JLabel {
    //
    // Init
    //
    private final BufferedImage buffer;
    private final Graphics g;
    private BufferedImage bg;

    private final int w; private final int h; // Internal width and height.
    private int x; private int y; // X and Y offsets of the final image.
    private int bgScroll;
    private int frame;

    private final Font font;
    private Color background; // = new Color(247, 247, 247);

    //
    // Construction
    //
    public FrameBuffer( int w, int h, int x, int y ){
        this.w = w; this.h = h;
        this.x = x; this.y = y;
        buffer = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        g = buffer.getGraphics();
        font = new Font( "Consolas", 1, 12 );
        bgScroll = 0;
    }

    //
    // Rendering Pipeline:
    public void newFrame(){
        // Instantiates the graphics object to use for drawing the frame.
        // That way, we don't need to make a new one for every method, and we can dispose of it at the end of the frame and start over.
        //buffer = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        //g = buffer.getGraphics();
        frame += 1;
        g.setColor( background );
        g.fillRect( 0, 0, w, h );

        g.setFont( font );
        g.setColor( Color.BLACK );
    }

    public void drawImage( BufferedImage img, int x, int y ){
        g.drawImage(img, x, y, null);
    }

    //
    // Title Screen
    public void drawTitle(){
        g.setColor( new Color(83, 83, 83) );
        g.setFont( new Font( "Cosolas", 1, 9 ) );
        g.drawString( String.format("Version %s", Engine.version), 246, 149 );

        bgScroll = 0;
    }

    //
    // Entities
    public void drawBackground( double scroll ){
        bgScroll += scroll;
        bgScroll = bgScroll % w;
        //System.out.println(bgScroll);
        g.drawImage( bg, bgScroll+x, 20+y, null );
        g.drawImage( bg, 300+bgScroll+x, 20+y, null );
    }
    public void drawEntity(Entity e) { g.drawImage( e.getSprite(), (int) (e.getX()+x), (int) (e.getY()+y), null ); }

    //
    // HUD Elements:
    public void drawScore( double score, double multiplier ) {
        g.setFont( new Font( "Consolas", 1, 12 ) );
        g.drawString( String.format("SCORE: %.0f", score), 5+x, 15+y );
        g.setFont( new Font( "Consolas", 1, 8 ) );
        g.drawString( String.format("x%.2f", multiplier), 5+x, 25+y );
    }
    public void drawFps( double dt ){
        g.setFont( new Font( "Consolas", 1, 12 ) );
        g.drawString( String.format("FPS: %.2f", 1/dt ), 5+x, 150+y );
    }
    public void drawRings( int rings ) {
        g.setFont( new Font( "Consolas", 1, 12 ) );
        g.drawString( String.format("RINGS: %s", rings), 225+x, 15+y );
    }

    //
    // Post-Processing:
    public void mirrorX(){}
    public void mirrorY(){}

    public void render( int new_w ) throws Exception {
        //BufferedImage resize = returnResized( new_w );
        //paintComponent( resize.getGraphics() ); // Not ideal to get the graphics component we JUST had, but whatever. I'll maybe fix it.

        int new_h = (int) ( Double.valueOf(h) * ( Double.valueOf(new_w) / Double.valueOf(w) ) );
        BufferedImage resize = new BufferedImage( new_w, new_h, BufferedImage.TYPE_INT_RGB );
        Graphics g1 = resize.getGraphics();

        g1.setColor( background );
        g1.fillRect( 0, 0, new_w, new_h );
        g1.drawImage( buffer, 0, 0, new_w, new_h, null );
        //dispose();
        //paintComponent(g1);

        //paint(g1);
        setIcon( new ImageIcon(resize) );
    }

    public void hold(){

    }

    // https://codingtechroom.com/question/display-image-java-swing
    /*
    @Override
    public void paintComponent(Graphics g){
        super.paintComponent(g);
    }
        */

    public void dispose(){ g.dispose(); }

    //
    // Access Methods
    //
    public BufferedImage getbuffer() { return buffer; }
    public int getFrame() { return frame; }

    //
    // Mutate Methods
    //
    public void setX( int x ) { this.x = x; }
    public void setY( int y ) { this.y = y; }
    public void setBackground( BufferedImage bg ) { this.bg = bg; }
    public void setBg( int r, int g, int b ) { this.background = new Color(r, g, b); }

} // </FrameBuffer>
// </>
