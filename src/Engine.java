

import Entities.*;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;

public class Engine {
    //
    // Init
    //
    public static final String version = "1.3";
    
    private int gamestate, frame;
    // gamestate; 0 = main menu; 1 = in-game;

    private long fstart;
    private final long start, fps;
    private double score, dt;
    private int highscore;
    private double ts = 1;
    private double multiplier;

    private final GameWindow window;
    private FrameBuffer fb;

    private int scrolled;

    private Sonic sonic;
    //
    // Construction
    //
    public Engine(int x, int y, double fps) throws Exception { // Create with default settings
        this.fps = (long) ( 1d/fps * 1000000000d );

        window = new GameWindow( x, y );
        fb = new FrameBuffer( 300, 169, 0, 0 );
        fb.setBounds(0, 0, x, y);
        fb.setBg( 247, 247, 247 );
        window.add(fb);
        fb.setBackground("foreground.png");

        //
        // Load High Score
        {
            try{
                try (FileReader reader = new FileReader( new File("data.txt") )) {
                    highscore = (int) reader.read();
                }
                System.out.format("\nHi-Score: %s\n", highscore);
            } catch (FileNotFoundException e) {
                highscore = 0;
                //new File( "data.txt" );
            }
        }

        gamestate = 0;

        start = System.nanoTime();
    } // </Engine()>

    public void gameLoop() throws Exception {
        boolean running = true;

        window.setVisible(true);
        newGame();
        gamestate = 0;

        while (running) {
            fstart = getTime();
            fb.newFrame();
            switch (gamestate){
                case 0 -> { waitStart(); }
                case 1 -> { inGame(); }
            }
            render();
            holdFrame();
            frame++;
        }
        quit();
    }

    public void update() throws Exception {
        fstart = getTime();
        fb.newFrame();
        switch (gamestate){
            case 0 -> { waitStart(); }
            case 1 -> { inGame(); }
        }
        render();
        dt = getTime() - fstart;
        frame++;
    }

    //
    // State Changes
    //
    public void newGame() throws Exception {
        gamestate = 1;
        dt = 1;
        ts = 1.0;
        score = 0;
        scrolled = 0;
        multiplier = 1;
        Entity.removeAll();

        sonic = new Sonic( 30, 66 );
        window.addKeyListener(sonic);
        Entity.add(sonic);
        System.gc();
    }

    //
    // Update
    public void waitStart() throws Exception{
        //try{
            fb.drawTitle();
            fb.drawHighScore(highscore);
            fb.drawBackground(0);
            sonic.update(frame, 1);

            if ( sonic.spacebar == true ) { newGame(); }

        //} catch ( NullPointerException e0 ) {}
    }

    public void inGame() throws Exception {
        if (frame % 6 == 0){
            multiplier = 1d + (double) sonic.getRings() / 50;
            score += 1 * multiplier;
            //if (score == 4) { ts = 10; }
        }
        if ( score <= 2000 ){
            if ( score < 100 ) {}
            else { ts = ( 1.0 + ( (score-100) / 1000) ); }
        }
        { // Spawning random entities
            int variance = ( (int) Math.random() * 150 ) - 75;
            if ( scrolled % (150+variance) == 0){
                if ( Math.random() >= 0.99 ){
                    Item.chaosEmerald();
                }
                else if ( Math.random() <= 0.9 ){
                    Entity.add( new Hazard(350, 69) );
                } else {
                    Item.spawnRow(3);
                }
            }
        }

        { // Score
            /*
            int rings = sonic.getRings();
            multiplier = 1f * ( rings/100f + 1f );
            double dscore = rings * multiplier;
            score += dscore * getDtDouble();
            */
            scrolled -= 2;
        }
        updateAll(); // Update all entities

        //
        // Rendering
        fb.drawBackground( ts );

        // Entities
        for ( Entity e: Entity.getEnts() ) { fb.drawEntity(e); }

        // HUD
        fb.drawScore(score, multiplier);
        fb.drawRings( sonic.getRings() );
        //fb.drawFps( getDtDouble() );

    } // </update()>

    //
    //
    //
    private void holdFrame() throws Exception {
        // It's kind of like a busy wait, but it only checks in intervals of 50000 nanoseconds (half a millisecond).
        // It's the best compromise I could come up with between accuracy and not eating up the entire CPU doing literally nothing.
        //

        Duration d = Duration.ofNanos( 100000 );
        while ( (getTime() - fstart) < fps ) { Thread.sleep(d); }
        dt = getTime() - fstart;

        /*
        double t = fps - ( getTime() - fstart );
        t = Math.round( t * Math.pow(10, 4) ) / Math.pow(10, 4);

        Duration d = Duration.ofNanos( (long) t );
        Thread.sleep( d );
        dt = fps - ( getTime() - fstart );
        */

    } // </holdFrame()

    public void updateAll() throws Exception{
        int r = 0; // The number of entities that need to be removed.
        ArrayList<Entity> id = new ArrayList<>(); // An array containing the indexes of the entities to remove.
        for ( Entity e : Entity.getEnts() ){
            e.update( frame, ts );
            if (e.getState() == -1) {
                // Is Sonic dead?
                if (e.equals(sonic)){
                    gamestate = 0;
                    System.out.format("\nYou died!\nScore: %s\n", (int) score );
                    // Is it a new Hi-Score?
                    if ( score > highscore ){
                        highscore = (int) score;
                        saveHighScore();
                        System.out.println( "New High-Score!" );
                    }

                    return;
                }
                // If it was an enemy, how many points do we add?
                addScore( e.getScore() * multiplier );
                id.add(e);
                r++;
            }
        }
        if ( r == 0 ){ return; }
        for ( Entity f : id ){ f.remove(); }
    }

    //
    public void render() throws Exception {
        //fb.setBounds( 0, 0, window.getWidth(), window.getHeight() );
        fb.render( window.getWidth() );
    }

    public void saveHighScore() {
        try{
            try (FileWriter writer = new FileWriter( new File("data.txt") )) {
                writer.write(highscore);
            }
        } catch ( IOException e ) {
            System.out.println("Error: Could not save score.");
        }
    }

    //
    // Access Methods
    //
    public double getFramerate(){ return (double) 1000000000d/dt; }
    public double getDtDouble() { return (double) ( dt / 1000000000d ); }

    public double getDt() { return dt; }

    public long getTime() {return System.nanoTime() - start; }

    //
    // Mutate Methods
    //
    public void addScore( double score ) { this.score += score; }
    public void setGameState(int gamestate) {
        this.gamestate = gamestate;
        System.gc();
    }

    public void setVisible() { window.setVisible(true); }

    //
    public void quit(){
        window.setVisible(false);
        window.dispose();
        fb = null;
        // Write Hi-Score to file, also.
    }
} // </Engine>
// </>
