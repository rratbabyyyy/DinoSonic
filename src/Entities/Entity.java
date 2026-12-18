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
import javax.imageio.ImageIO;

abstract public class Entity {
    //
    // Init
    //

    //
    // Static Fields
    //
    private static final ArrayList<Entity> entities = new ArrayList<>();

    private BufferedImage[] sprites;
    private int spriteid, state;
    private double x, y;
    private final int w, h;
    //private int width, height;
    private byte tag;   // The entity's tag is used as a shorthand for which behaviour to trigger when Sonic collides with it.
                        // 0=no-collide; 1=hazard; 2=item;
    private Rectangle bounds;

    private final String name;

    // Construction
    public Entity( String name, String[] spritenames, int x, int y, int w, int h ) throws Exception {
        this.name = name;
        this.sprites = loadSprites( spritenames, name );
        this.spriteid = 0;

        this.x = x; this.y = y;
        this.w = w; this.h = h;
        //this.w = sprites[0].getWidth(); this.h = sprites[0].getHeight();
        this.setBounds(new Rectangle(x,y,w,h));

        this.set_state(0);
    }
    public BufferedImage[] loadSprites( String[] snames, String name ) throws IOException {
        // snames = { "sonic_run1", "sonic_run2", "sonic_ball1", "sonic_ball2"; }
        // path = "resources/sprites/sonic"
        sprites = new BufferedImage[ snames.length ];
        name = String.format("resources/sprites/%s/%s.png", name, "/%s" );
        File f;
        int c = 0;
        for ( String s : snames ){
            f = new File( String.format( name, s ) );
            sprites[c] = ImageIO.read( f );
            c += 1;
        }
        return sprites;
    } // </loadSprites>
    //
    // Static Methods
    public static void add(Entity e){ entities.add(e); }
    public static void remove(int i){ entities.remove(i); }
    public void remove() { entities.remove(this); }
    public static void removeAll() { entities.clear(); }

    //
    // Update
    //
    abstract public void update( double dt, double ts, int frame ); // DeltaTime and TimeScale
    abstract public void onCollide(Entity e);
    public void die() {this.set_state(-1);}
    //
    // Mutate Methods
    //
    public void set_sprite( int spriteid ){ this.spriteid = spriteid; }
    public void set_state( int state ) { this.state = state; }
    public void set_x( int x ) { this.x = x; }
    public void set_y( int y ) { this.y = y; }
    public void setTag( int tag ) { this.tag = (byte) tag; }
    public void setBounds( Rectangle bounds ) {this.bounds = bounds;}

    public void setPos(int x, int y) { this.x = x; this.y = y; this.bounds = new Rectangle(x,y,w,h); }
    public void addVector(double x, double y){ this.x = get_x()+x;this.y = get_y()+y; this.bounds= new Rectangle( (int) this.x, (int) this.y,this.w,this.h); }
    //
    // Access Methods
    //
    public static ArrayList<Entity> getEnts() { return entities; }

    public BufferedImage get_sprite() { return sprites[spriteid]; }
    public String get_name() { return name; }
    public int get_spriteid() { return spriteid; }
    public double get_x() { return x; }
    public double get_y() { return y; }
    public int getState() { return state; }
    public byte getTag() { return tag; }
    public Rectangle getBounds() { return bounds; }

} // </Entity>
// </>