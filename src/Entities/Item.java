/*
Ring

Created 14 December, 2026
*/

package Entities;

public class Item extends Entity {
    //
    // Construction
    //
    public Item( String name, int x, int y ) throws Exception {
        super( name, x, y, 20, 20, 3);
        // Default sprite
        setTag(3);
        setXVec(-2);
    } // </Ring()>

    public static void spawnRow( int rings ) throws Exception {
        // Spawn a row of rings, with a chance of spawning in the air.
        int y = 66;
        if ( Math.random() > 0.5 ) { y -= 30; }
        for (int i = 1; i < rings + 1; i++){
            entities.add( new Item( "ring", (300 + 30*i), y ) );
        }
    }

    public static void chaosEmerald() throws Exception {
        entities.add( new Item( "emerald", 300, 66 ) );
    }

    //
    // Update
    //
    /*
    @Override
    public void update( double dt ) {
        //set_x( get_x() - 2 );
        addVector( -2, 0 );
        if ( getX() <= -20 ){ die(); }
        animUpdate( getLifeTime(), dt );
        //if (this.get_x() <= 40) { die(); }

    } // </update()>
    */
    @Override
    public void animUpdate( int frame, double dt ){
        //double gt = frame * ts;
        switch ( getName() ) {
            case "ring" -> {
                if ( frame % 10 == 0 ) {
                    if ( getSprite().equals("ring1.png") )
                    { setSprite("ring2.png"); }
                    else { setSprite("ring1.png"); }
                }
            }
            case "emerald" -> {
                if ( frame % 2 == 0 ) {
                    if ( getSprite().equals("emerald1.png") )
                    { setSprite("emerald2.png"); }
                    else { setSprite("emerald1.png"); }
                }
            }

        }
    } // </animUpdate()>
    @Override
    public void onCollide(Entity e){
        die();
    }

    @Override
    public void die(){
        this.setState(-1);
    }
} // </Ring>
// </>