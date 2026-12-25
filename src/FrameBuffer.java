

/*
Hypothesis:
Making FrameBuffer extend from JLabel and directly be the component contained in GameWindow will be good and stuff.
It cuts out CustomLabel1 as the middleman at least.

*/

import Entities.Entity;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

public class FrameBuffer {
    //
    // Init
    //
    private HashMap<String, BufferedImage> sprites;

    private final BufferedImage buffer;
    private Graphics2D g;
    private String bg;

    private final int w; private final int h; // Internal width and height.
    private int x, y; // X and Y offsets of the final image.
    private float bgScroll;

    private final Color[] palette;
    private float scale;

    //
    // Construction
    //
    public FrameBuffer( int w, int h, int out_w, int out_h, int x, int y ){
        System.out.println("Initializing frame buffer");
        scale = (float) out_w / (float) w;
        this.w = (int) ( w * scale ); this.h = (int) ( h * scale );
        this.x = x; this.y = y;

        sprites = new HashMap<>();
        {
        // Cache all sprites
        //
            String[] paths = { "resources/sprites/sonic", "resources/sprites/ring", "resources/sprites/hazard", "resources/sprites/world", "resources/sprites/custom" };

            System.out.println( "Caching sprites..." );

            for ( String path: paths ) {
                System.out.format( "\nReading path '%s'\n", path );
                File[] dir = ( new File( path ) ).listFiles();  // dir = The list of files within the sprite directory.
                                                                // Still needs to be culled down.
                BufferedImage og;
                BufferedImage scaled;
                Graphics2D sg;
                for (File f: dir){
                    try {
                        og = (BufferedImage) ImageIO.read( f );
                        scaled = new BufferedImage( scaled( og.getWidth() ), scaled( og.getHeight() ), BufferedImage.TYPE_4BYTE_ABGR );

                        sg = scaled.createGraphics();
                        sg.drawImage(og, 0, 0, scaled.getWidth(), scaled.getHeight(), null);

                        sprites.put( f.getName(), scaled );
                        System.out.format( "Cached sprite '%s'\n", f.getName() );
                    }
                    catch ( IOException e0 ){ System.out.format("Invalid file: %s\n", f.getName()); }
                    catch ( NullPointerException e1 ) {}
                }
            }
            System.out.println("\nSprite caching complete.");
        }

        buffer = new BufferedImage( this.w, this.h, BufferedImage.TYPE_BYTE_GRAY );
        bgScroll = 0;

        palette = new Color[3];
        palette[0] = new Color( 0, 0, 0 );
        palette[1] = new Color( 87, 87, 87 );
        palette[2] = new Color( 247, 247, 247 );

        System.out.format( "\nInternal Resolution: %sx%s\n", out_w, out_h );

        System.out.println("Frame buffer initialized");
    }

    //
    // Operations
    public final int scaled( double pos ){
        return (int) Math.round( pos * scale );
    }

    //
    // Rendering Pipeline:
    public void newFrame() {
        g = (Graphics2D) buffer.getGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        g.setColor( palette[2] );
        g.fillRect( 0, 0, w, h );

        // g.setColor( palette[0] );
    }

    public void drawImage( BufferedImage img, int x, int y ){
        g.drawImage( img, x + this.x, y + this.y, null );
    }

    //
    // Title Screen
    public void drawTitle(){
        drawImage( sprites.get("menu.png"), 0, (int) (-6 * scale) );
        // g.setColor( new Color(83, 83, 83) );
        // g.setFont( new Font( "Consolas", 1, 9 * (int) scale ) );
        // g.drawString( String.format("Version %s", Engine.getVersion() ), 242 * (int) scale, 149 * (int) scale );
        bgScroll = 0;
    }

    //
    // Entities
    public void drawBackground( double ts ){
        bgScroll += -2*ts;
        g.drawImage( sprites.get( bg ), scaled( bgScroll % 300 ), scaled( 20 ), null );
        g.drawImage( sprites.get( bg ), scaled( bgScroll % 300 ) + w, scaled( 20 ), null );
    }
    public void drawEntity( Entity e ) {
        g.drawImage( sprites.get( e.getSprite() ), scaled( e.getX() ), scaled( e.getY() ), null );
    }

    //
    // HUD Elements:
    public void drawScore( float score, float multiplier ) {
        g.setColor( palette[1] );

        g.setFont( new Font( "Consolas", 1, scaled(12) ) );
        g.drawString( String.format("SCORE: %.0f", score), scaled(5), scaled(15) );
        g.setFont( new Font( "Consolas", 1, scaled(8) ) );
        g.drawString( String.format("x%.2f", multiplier), scaled(5), scaled(25) );
    }

    public void drawHighScore( int score ){
        g.setColor( palette[1] );

        g.setFont( new Font( "Consolas", 1, scaled(12) ) );
        g.drawString( String.format("Hi-Score: %s", score), scaled(5), scaled(15) );
    }

    public void drawFps( float dt ){
        g.setFont( new Font( "Consolas", 1, 12 * (int) scale ) );
        g.drawString( String.format("FPS: %.2f", 1/dt ), 5 * (int) scale + x, 150 * (int) scale + y );
    }
    public void drawRings( int rings ) {
        g.setColor( palette[1] );

        g.setFont( new Font( "Consolas", 1, 12 * (int) scale ) );
        // g.drawString( String.format("RINGS: %s", rings), (int) (225*scale)+x, (15+y) );
        g.drawString( String.format("RINGS: %s", rings), w - scaled( 60 ), scaled(15) );
    }

    //
    // Post-Processing:
    public void mirrorX(){}
    public void mirrorY(){}

    /*
    public void invert(){
        int r; int g; int b;
        for ( int y = 0; y < h; y++ ){
            for ( int x = 0; x < w; x++ ){
                r = buffer.getRGB(x, y);
                buffer.setRGB(x, y, );
            }
        }
    }
    */

    public Graphics2D renderGraphics(){
        //System.out.println( g.hashCode() );
        return g;
    }
    public ImageIcon renderIcon(){
        return new ImageIcon(buffer);
    }

    public BufferedImage render() throws Exception {
        return buffer;
    }
    /*
    public BufferedImage renderScaled( int out_w ) throws Exception {
        BufferedImage resize = new BufferedImage(w, h, BufferedImage.TYPE_BYTE_GRAY);
        int new_h = (int) ( Double.valueOf(h) * ( Double.valueOf(out_w) / Double.valueOf(w) ) );

        g1 = resize.createGraphics();
        //g1.setRenderingHint( RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR );
        //g1.setRenderingHint( RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED );
        //g1.setRenderingHint( RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

        g1.setColor( background );
        g1.fillRect( 0, 0, out_w, out_h );
        g1.drawImage( buffer, 0, 0, out_w, new_h, null );

        //g1.dispose(); g.dispose();
        return resize;

        //renderTime = System.nanoTime() - renderStart;
    }
    */

    //
    // Mutate Methods
    //
    public void setX( int x ) { this.x = x; }
    public void setY( int y ) { this.y = y; }
    public void setBackground( String bg ) { this.bg = bg; }

} // </FrameBuffer>
// </>
