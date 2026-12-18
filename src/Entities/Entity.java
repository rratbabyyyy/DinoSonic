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
    private static final ArrayList<Entity> entities = new ArrayList<>();
    private static final HashMap<String, BufferedImage> sprites = cacheSprites();

    private BufferedImage sprite;
    
    private int spriteid, state;
    private double x, y;
    private final int w, h; // The width and height of the entity's hitbox.
    private int tag;   // The entity's tag is used as a shorthand for which behaviour to trigger when Sonic collides with it.
                        // 0=no-collide; 1=hazard; 2=enemy; 3=ring;
    private Rectangle bounds;
    private final String name;

    // Construction
    public Entity( String name, int x, int y, int w, int h, int tag ) throws Exception {
        this.name = name;
        this.x = x; this.y = y;
        this.w = w; this.h = h;
        this.tag = tag;
        this.bounds = new Rectangle(x,y,w,h);
        this.state = 0;
    }
    /*
    
    [ W A R N I N G ! ! ! ]
    This method was shit.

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
    */
    
    //
    // Static Methods

    // ArrayList Management
    public static void add(Entity e){ entities.add(e); }
    public static void remove(int i){ entities.remove(i); }
    public void remove() { entities.remove(this); }
    public static void removeAll() { entities.clear(); }

    // Per-subclass
    public static HashMap<String, BufferedImage> cacheSprites(){
        // Loads the sprite sheet used for each Entity subclass as a static HashMap.
        // That way, every object gets to share. Y'know, inheritance.
        //
        String[] paths = {"resources/sprites/sonic", "resources/sprites/ring", "resources/sprites/hazard"};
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
    public static void trashSprites( HashMap<String, BufferedImage> sprites ){
        // Unloads sprites. Nuff said.
        sprites = null;
    }

    //
    // Update
    //
    abstract public void update( double dt, double ts, int frame ); // DeltaTime and TimeScale
    abstract public void onCollide(Entity e);
    public void die() { this.set_state(-1); }
    //
    // Mutate Methods
    //
    public void setSprite( String name ){ this.sprite = getSprite(name);  }

    public void set_state( int state ) { this.state = state; }
    public void set_x( int x ) { this.x = x; }
    public void set_y( int y ) { this.y = y; }
    public void setTag( int tag ) { this.tag = tag; }
    public void setBounds( Rectangle bounds ) {this.bounds = bounds;}

    public void setPos(int x, int y) { this.x = x; this.y = y; this.bounds = new Rectangle(x,y,w,h); }
    public void addVector(double x, double y){ this.x = getX()+x;this.y = getY()+y; this.bounds= new Rectangle( (int) this.x, (int) this.y,this.w,this.h); }
    //
    // Access Methods
    //
    public static ArrayList<Entity> getEnts() { return entities; }
    public BufferedImage getSprite() { return this.sprite; }
    public static BufferedImage getSprite( String key ) { return sprites.get( key ); }

    public String get_name() { return name; }
    public int get_spriteid() { return spriteid; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getState() { return state; }
    public int getTag() { return tag; }
    public Rectangle getBounds() { return bounds; }

} // </Entity>
// </>