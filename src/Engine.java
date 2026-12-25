

import Entities.*;
import JSwing.GameWindow;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;

public class Engine {
    //
    // Init
    //
    private static final String version = "1.4";
    public static String getVersion() {
        return version;
    }
    
    private int gamestate, frame;
    // gamestate; 0 = main menu; 1 = in-game;

    // private long fstart;
    private final long start;
    private float score, dt;
    private int highscore;
    private float ts = 1;
    private float multiplier;

    private final GameWindow window;
    public FrameBuffer fb;

    private int nextSpawn;

    private Sonic sonic;
    //
    // Construction
    //
    public Engine(int x, int y) throws Exception { // Create with default settings
        window = new GameWindow( x, y );
        createFrameBuffer(x, y);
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

        fb.setBackground("foreground.png");

        sonic = new Sonic(30, 66);
        window.addKeyListener(sonic);

        gamestate = 0;
        start = System.nanoTime();

        update();
    } // </Engine()>

    public final void update() throws Exception {
        // dt = System.nanoTime() - fstart;
        fb.newFrame();
        switch (gamestate){
            case 0 -> { waitStart(); }
            case 1 -> { inGame(); }
        }
        render();
        frame++;
    }

    public final void createFrameBuffer( int w, int h ){
        window.setSize(w, h);
        fb = new FrameBuffer(300, 169, w, h, 0, 0);
    }

    //
    // State Changes
    public void newGame() throws Exception {
        Entity.removeAll();
        dt = 1;
        ts = 1f;
        score = 0;
        multiplier = 1f;

        window.removeKeyListener(sonic);
        sonic = new Sonic( 30, 66 );
        window.addKeyListener(sonic);
        Entity.add(sonic);
        setGameState(1);

        System.out.println( "\nStarted new game" );
    }

    //
    // Update
    public void waitStart() throws Exception{
        //try{
            fb.drawTitle();
            fb.drawHighScore(highscore);
            fb.drawBackground(0);
            sonic.update(frame, 1);
            if ( sonic.enter == true ) { newGame(); }

        //} catch ( NullPointerException e0 ) {}
    }

    public void inGame() throws Exception {
        if ( sonic.esc == true ){ System.out.println("Reset"); setGameState(0); }

        if (frame % 6 == 0){
            multiplier = 1f + (float) ( sonic.getRings() / 20f );
            score += 1 * multiplier;
        }
        if ( score <= 3000 ){
            if (score > 100) { ts = ( 1f + ( ( score - 100f ) / 2000f ) ); }
        }
        //
        // Spawn entities
        {
            nextSpawn -= 2*ts;
            if ( nextSpawn <= 0 ){
                    int rand = randInt( 0, 100 );
                    if ( rand == 100 ) { Item.chaosEmerald(); }
                    else if ( rand < 75 ) { Entity.add( new Hazard( 330 , 69 ) ); }
                    else { Item.spawnRow( 3 ); }
                    nextSpawn = randInt( 120, 240 );
            }
        }
        updateAll(); // Update all entities

        //
        // Rendering
        fb.drawBackground( ts );

        // Entities
        for ( Entity e: Entity.getEnts() ) { fb.drawEntity(e); }

        // HUD
        fb.drawScore( score, multiplier );
        fb.drawRings( sonic.getRings() );

    } // </update()>

    public void updateAll() throws Exception{
        int r = 0; // The number of entities that need to be removed.
        ArrayList<Entity> id = new ArrayList<>(); // An array containing the indexes of the entities to remove.
        for ( Entity e : Entity.getEnts() ){
            e.update( frame, ts );
            if (e.getState() == -1) {
                // Is Sonic dead?
                if (e.equals(sonic)){
                    setGameState(0);
                    System.out.format("\nYou died!\nScore: %s\n", (int) score );
                    // Is it a new Hi-Score?
                    if ( score > highscore ){
                        highscore = (int) score;
                        saveHighScore();
                        System.out.println( "New High-Score!" );
                    }
                    Entity.removeAll();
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
        window.display.setIcon( fb.renderIcon() );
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
    // Static Methods
    public static int randInt( int a, int b ){
        // Returns a random integer in range [a, b]
        return (int) Math.round( ( Math.random() * ( b - a ) ) ) + a;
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
    public void addScore( float score ) { this.score += score; }
    public void setGameState(int gamestate) {
        this.gamestate = gamestate;
        System.gc();
    }

    public void setDt( long dt ) { this.dt = dt; }

    public void setVisible() { window.setVisible(true); }

    //
    public void quit(){
        window.setVisible(false);
        //window.dispose();
        fb = null;
        // Write Hi-Score to file, also.
    }
} // </Engine>
// </>