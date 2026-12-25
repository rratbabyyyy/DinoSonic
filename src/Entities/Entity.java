/*
Entity

Created 12 December, 2026

README:
The abstract class that all dynamic game objects inherit from.
*/

package Entities;

import java.awt.Rectangle;
import java.util.ArrayList;

abstract public class Entity {
    //
    // Init
    //

    //
    // Static Fields
    protected static final ArrayList<Entity> entities = new ArrayList<>();
    //public static int frame;
    //public static double ts;

    //
    // Non-Static Fields
    private String sprite; // 'frame.png'
    private int state; // 0 = alive; -1 = dead and queued for removal.
    private float x, y; // The X and Y components of the entity's position.
    //private final int w, h; // The width and height of the entity's hitbox.
    private int tag;   // The entity's tag is used as a shorthand for which behaviour to trigger when Sonic collides with it.
                        // 0=no-collide; 1=hazard; 2=enemy; 3=ring;
    private Rectangle bounds; // The entity's hitbox.
    private final String name;

    private float xVec, yVec;

    private int score; // The score value to add upon death.

    // Construction
    public Entity( String name, int x, int y, int w, int h, int tag ) throws Exception {
        this.name = name;
        this.x = x; this.y = y;
        this.tag = tag;
        this.bounds = new Rectangle(x,y,w,h);
        this.state = 0;
        //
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

    //
    // Update
    //
    public void update( int frame, float ts){
        updateVec(xVec * ts, yVec * ts);
        animUpdate(frame);
        if ( getX() < -100 ) { die(); }
    }
    abstract public void onCollide(Entity e);
    public void die() { this.setState(-1); }

    //
    // Animation Methods
    abstract public void animUpdate( int frame );

    public void animToggle( String f1, String f2, int freq, int frame ){
        // Toggles between two frames of animation every few frames, at a given frequency.
        //
        // Currently, no animation is longer than two frames, so I may not need to implement an
        // animCycle method.
        if ( frame % freq == 0 ){
            if ( sprite.equals(f2) ) {
                sprite = f1;
            } else { sprite = f2; }
        }
    }

    //
    // Mutate Methods
    //
    public void setSprite( String sprite ){ this.sprite = sprite;  }

    public String getName() { return name; }

    public void setState( int state ) { this.state = state; }
    public void setX( float x ) { this.x = x; }
    public void setY( float y ) { this.y = y; }
    public void setTag( int tag ) { this.tag = tag; }
    public void setBounds( Rectangle bounds ) { this.bounds = bounds; }

    //
    // Vectors
    public void setXVec( float xVec ) { this.xVec = xVec; }
    public void addXVec( float xVec ) { this.xVec += xVec; }
    public double getXVec() { return xVec; }
    // yVec
    public void setYVec( float yVec ) { this.yVec = yVec; }
    public void addYVec( float yVec ) { this.yVec += yVec; }
    public float getYVec() { return yVec; }
    // Total
    public void updateVec( float xVec, float yVec ){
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
    
    public float getX() { return x; }
    public float getY() { return y; }
    public int getState() { return state; }
    public int getTag() { return tag; }
    public Rectangle getBounds() { return bounds; }

} // </Entity>
// </>