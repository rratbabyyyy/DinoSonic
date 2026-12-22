

/*
Hypothesis:
Making FrameBuffer extend from JLabel and directly be the component contained in GameWindow will be good and stuff.
It cuts out CustomLabel1 as the middleman at least.

*/

import Entities.Entity;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import javax.imageio.ImageIO;
import javax.swing.*;

public class FrameBuffer extends JLabel {
    //
    // Init
    //
    private final BufferedImage buffer;
    private final BufferedImage resize;
    private Graphics g;
    private BufferedImage bg;

    private HashMap<String, BufferedImage> sprites;

    private final int w; private final int h; // Internal width and height.
    private int x; private int y; // X and Y offsets of the final image.
    private double bgScroll;

    private final Font font;
    private Color background; // = new Color(247, 247, 247);

    //
    // Construction
    //
    public FrameBuffer( int w, int h, int x, int y ){
        this.w = w; this.h = h;
        this.x = x; this.y = y;
        sprites = new HashMap<>();
        {
        // Cache all sprites
        //
            String[] paths = { "resources/sprites/sonic", "resources/sprites/ring", "resources/sprites/hazard", "resources/sprites/world" };

            System.out.println( "Caching sprites" );
            for (String path: paths){
                System.out.format( "\nReading path '%s'\n", path );
                File[] dir = ( new File( path ) ).listFiles();  // dir = The list of files within the sprite directory.
                                                                // Still needs to be culled down.
                for (File f: dir){
                    try {
                        sprites.put( f.getName(), ImageIO.read(f) );
                        System.out.format( "Cached sprite '%s'\n", f.getName() );
                    } //
                    catch (IOException e){ System.out.format("Invalid file: %s\n", f.getName()); } // Any files that can't be read as an image are skipped.
                }
            }

            System.out.println("\nSprite caching complete.");
        }

        buffer = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        resize = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_RGB);
        //g = buffer.getGraphics();
        font = new Font( "Consolas", 1, 12 );
        bgScroll = 0;
    }

    //
    // Rendering Pipeline:
    public void newFrame(){
        // Instantiates the graphics object to use for drawing the frame.
        // That way, we don't need to make a new one for every method, and we can dispose of it at the end of the frame and start over.
        //buffer = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        g = buffer.getGraphics();
        g.setColor( background );
        g.fillRect( 0, 0, w, h );

        g.setFont( font );
        g.setColor( Color.BLACK );
    }

    public void drawImage( BufferedImage img, int x, int y ){
        g.drawImage(img, x + this.x, y + this.y, null);
    }

    //
    // Title Screen
    public void drawTitle(){
        drawImage( sprites.get("menu.png"), 0, -6 );

        g.setColor( new Color(83, 83, 83) );
        g.setFont( new Font( "Consolas", 1, 9 ) );
        g.drawString( String.format("Version %s", Engine.version), 242, 149 );

        bgScroll = 0;
    }

    //
    // Entities
    public void drawBackground( double ts ){
        bgScroll += -2*ts;
        //bgScroll = bgScroll % w;
        g.drawImage( bg, (int) ( (bgScroll+x)%w), 20+y, null );
        g.drawImage( bg, (int) ( (bgScroll+x)%w)+w, 20+y, null );
    }
    public void drawEntity(Entity e) { g.drawImage( sprites.get( e.getSprite() ), (int) (e.getX()+x), (int) (e.getY()+y), null ); }

    //
    // HUD Elements:
    public void drawScore( double score, double multiplier ) {
        g.setFont( new Font( "Consolas", 1, 12 ) );
        g.drawString( String.format("SCORE: %.0f", score), 5+x, 15+y );
        g.setFont( new Font( "Consolas", 1, 8 ) );
        g.drawString( String.format("x%.2f", multiplier), 5+x, 25+y );
    }

    public void drawHighScore( int score ){
        g.setFont( new Font( "Consolas", 1, 12 ) );
        g.drawString( String.format("Hi-Score: %s", score), 5+x, 15+y );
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
        int new_h = (int) ( Double.valueOf(h) * ( Double.valueOf(new_w) / Double.valueOf(w) ) );
        Graphics g1 = resize.getGraphics();

        g1.setColor( background );
        g1.fillRect( 0, 0, new_w, new_h );
        g1.drawImage( buffer, 0, 0, new_w, new_h, null );

        g1.dispose(); g.dispose();
        setIcon( new ImageIcon(resize) );
    }

    //
    // Mutate Methods
    //
    public void setX( int x ) { this.x = x; }
    public void setY( int y ) { this.y = y; }
    public void setBackground( String bg ) { this.bg = sprites.get(bg); }
    public void setBg( int r, int g, int b ) { this.background = new Color(r, g, b); }

} // </FrameBuffer>
// </>
