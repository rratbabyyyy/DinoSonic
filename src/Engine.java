

import Entities.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.time.Duration;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class Engine {
    //
    // Init
    //

    private int gamestate, frame;
    // gamestate; 0 = main menu; 1 = in-game;

    private long fstart;
    private final long gstart, fps;
    private double score, dt, ts;
    private double multiplier;

    private final GameWindow window;
    private FrameBuffer fb;

    private int scrolled;

    Sonic sonic;
    //
    // Construction
    //
    public Engine(int x, int y, double fps) throws Exception { // Create with default settings
        this.fps = (long) ( 1d/fps * 1000000000d );

        window = new GameWindow( x, y );
        fb = new FrameBuffer( 300, 169, 0, 0 );
        fb.setBounds(0, 0, x, y);
        fb.setBg( 247, 247, 247 );
        //canvas = window.getCanvas();

        window.add(fb);
        fb.setBackground((BufferedImage) (ImageIO.read(new File("resources/sprites/world/foreground.png"))));
        gstart = System.nanoTime();
        window.setVisible(true);
    } // </Engine()>

    //
    // State Changes
    //
    public void newGame() throws Exception {
        gamestate = 1;
        dt = 1;
        frame = 1;
        ts = 1;
        score = 0;
        ts = 1;

        sonic = new Sonic( 30, 66 );
        Entity.add(sonic); // Spawn Sonic
        //sonic.setGodMode(true);

        window.addKeyListener(sonic);
        scrolled = -2;
        while (gamestate == 1){
            update();
        }
        quit();
    }

    //
    // Update
    public void update() throws Exception {
        fstart = getTime();
        // 1. Initialize the screen buffer
        // The internal resolution is 300x225, but it gets scaled up to 1280x960.

        // 4.
        // Scroll the screen and update the score counter (if gamestate == 1).
        if (frame % 6 == 0){ score++; }
        {
            int variance = ( (int) Math.random() * 150 ) - 75;
            if ( scrolled % (150+variance) == 0){
                if ( Math.random() <= 0.9 ){
                    Entity.add( new Hazard(300, 69) );
                } else {
                    Entity.add( new Ring(300, 66) );
                    Entity.add( new Ring(330, 66) );
                    Entity.add( new Ring(360, 66) );
                }
            }
        }
        //
        // Score
        {
        int rings = sonic.getRings();
        multiplier = 1f * ( rings/100f + 1f );
        double dscore = rings * multiplier;
        score += dscore * getDtDouble();
        }
        updateAll(); // Update all entities
        renderPipeline(); // Render the screen
        scrolled += -2;
        //
        // 6. If there's still time, keep holding the frame.
        holdFrame();
        frame++;
        //System.out.println( getSpeedFactor() );
    } // </update()>

    //
    //
    //
    private void holdFrame() throws Exception {
        // It's kind of like a busy wait, but it only checks in intervals of 50000 nanoseconds (half a millisecond).
        // It's the best compromise I could come up with between accuracy and not eating up the entire CPU doing literally nothing.
        //
        Duration d = Duration.ofNanos( 50000 );
        while ( (getTime() - fstart) < fps ) { Thread.sleep(d); }
        dt = getTime() - fstart;

    } // </holdFrame()

    public void updateAll() throws Exception{
        int r = 0; // The number of entities that need to be removed.
        ArrayList<Entity> id = new ArrayList<>(); // An array containing the indexes of the entities to remove.
        for ( Entity e : Entity.getEnts() ){
            e.update( getDtDouble(), ts, frame );
            if (e.getState() == -1) {
                if (e.get_name().equals("sonic")){gamestate = 0; return;}
                id.add(e);
                r++;
            }
        }
        if ( r == 0 ){ return; }
        for ( Entity f : id ){ f.remove(); }
    }

    //
    public void renderPipeline() throws Exception {
        //double rstart = System.nanoTime();
        // Init
        fb.newFrame();
        // Background
        fb.drawBackground(-2);
        // HUD
        fb.drawRings( sonic.getRings() );
        //fb.drawFps( getDtDouble() );
        fb.drawScore(score, multiplier);
        // Entities
        for (Entity e: Entity.getEnts()){ fb.drawEntity(e); }
        // Output
        fb.setBounds( 0, 0, window.getWidth(), window.getHeight() );
        fb.render( window.getWidth() );
        //System.out.println(  ( (double) System.nanoTime() - rstart ) / 1000000000 );
    }

    //
    // Access Methods
    //
    public double getFramerate(){ return (double) 1000000000d/dt; }
    public int get_frame() { return this.frame; }
    public double getDtDouble() { return (double) ( dt / 1000000000d ); }

    public long getTime() {return System.nanoTime() - gstart; }

    public double getGt() { return ( (double) System.nanoTime() - (double) gstart ) / 1000000000d; }
    public int getGtInt() { return (int) ( dt / 1000000000d ); }
    public double getSpeedFactor() { return (double) dt / (double) fps; }

    //
    // Mutate Methods
    //
    public void addScore( int score ) { this.score += score; }

    //
    public void quit(){
        window.setVisible(false);
        window.dispose();
        fb = null;
        // Write Hi-Score to file, also.
    }
} // </Engine>
// </>