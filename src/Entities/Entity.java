/*
Entity

Created 12 December, 2026
*/

package Entities;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import javax.imageio.ImageIO;

abstract public class Entity {
    //
    // Init
    //

    //
    // Static Fields
    //
    protected static final ArrayList<Entity> entities = new ArrayList<>();

    private String sprite;
    
    private int state;
    private double x, y;
    private final int w, h; // The width and height of the entity's hitbox.
    private int tag;   // The entity's tag is used as a shorthand for which behaviour to trigger when Sonic collides with it.
                        // 0=no-collide; 1=hazard; 2=enemy; 3=ring;
    private Rectangle bounds;
    private final String name;

    private double xVec, yVec;

    private int score; // The score value to add upon death.

    // Construction
    public Entity( String name, int x, int y, int w, int h, int tag ) throws Exception {
        this.name = name;
        this.x = x; this.y = y;
        this.w = w; this.h = h;
        this.tag = tag;
        this.bounds = new Rectangle(x,y,w,h);
        this.state = 0;
        // Set the initial sprite
        switch (name){
            // Playable
            case "sonic" -> { sprite = "run1.png"; }
            // Hazard
            case "spikes" -> { sprite = "spikes.png"; }
            case "spikes2" -> { sprite = "spikes2.png"; }
            case "motobug" -> { sprite = "motobug.png"; }
            case "buzzbomber" -> { sprite = "buzzbomber.png"; }
            case "rocket" -> { sprite = "rocket1.png"; }
            // Item
            case "ring" -> { sprite = "ring1.png"; }
            case "emerald" -> { sprite = "emerald1.png"; }
            // default
            default -> { sprite = "ball2.png"; }
        }
    }

    //
    // Static Methods

    // ArrayList Management
    public static void add(Entity e){ entities.add(e); }
    public static void remove(int i){ entities.remove(i); }
    public void remove() { entities.remove(this); }
    public static void removeAll() { entities.clear(); }

    public HashMap<String, BufferedImage> cacheSprites(){
        // Loads the sprite sheet used for each Entity subclass as a static HashMap.
        // That way, every object gets to share. Y'know, inheritance.
        //
        String[] paths = {"resources/sprites/sonic", "resources/sprites/ring", "resources/sprites/hazard", "resources/sprites/world"};
        //[] paths = ( new File("resources/sprites") ).listFiles();
        HashMap<String, BufferedImage> sprites = new HashMap<>();

        for (String path: paths){
            // Before this, I was loading the sprites per-object.
            File[] dir = ( new File( path ) ).listFiles();  // dir = The list of files within the sprite directory.
                                                            // Still needs to be culled down.
            for (File f: dir){
                try { sprites.put( f.getName(), ImageIO.read(f) ); } //
                catch (IOException e){} // Any files that can't be read as an image are skipped.
            }
        }
        return sprites;
    } // </>

    //
    // Update
    //
    public void update( int frame, double ts){
        updateVec(xVec * ts, yVec * ts);
        animUpdate(frame, ts);
        if ( getX() < -100 ) { die(); }
    }
    abstract public void onCollide(Entity e);
    abstract public void animUpdate(int frame, double ts);
    public void die() { this.setState(-1); }
    //
    // Mutate Methods
    //
    public void setSprite( String sprite ){ this.sprite = sprite;  }

    public String getName() { return name; }

    public void setState( int state ) { this.state = state; }
    public void setX( double x ) { this.x = x; }
    public void setY( double y ) { this.y = y; }
    public void setTag( int tag ) { this.tag = tag; }
    public void setBounds( Rectangle bounds ) { this.bounds = bounds; }

    //
    // Vectors
    public void setXVec(double xVec) { this.xVec = xVec; }
    public void addXVec(double xVec) { this.xVec += xVec; }
    public double getXVec() { return xVec; }
    // yVec
    public void setYVec(double yVec) { this.yVec = yVec; }
    public void addYVec(double yVec) { this.yVec += yVec; }
    public double getYVec() { return yVec; }
    // Total
    public void updateVec( double xVec, double yVec ){
        x += xVec; y += yVec;
        bounds.setLocation( (int) x, (int) y );
    }
    public void updateVec() {
        x += xVec; y += yVec; // Positive X moves left, positive Y moves up.
        bounds.setLocation( (int) x, (int) y ); // Bounds can only take integer values.
    }
    //
    // Access Methods
    //
    public static ArrayList<Entity> getEnts() { return entities; }
    public String getSprite() { return this.sprite; }
    //public static BufferedImage getSprite( String key ) { return sprites.get( key ); }

    public int getScore() { return score; }
    public void setScore( int score ) { this.score = score; }
    
    public double getX() { return x; }
    public double getY() { return y; }
    public int getState() { return state; }
    public int getTag() { return tag; }
    public Rectangle getBounds() { return bounds; }

} // </Entity>
// </>