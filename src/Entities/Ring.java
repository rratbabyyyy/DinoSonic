/*
Ring

Created 14 December, 2026
*/

package Entities;

public class Ring extends Entity {
    //
    // Construction
    //
    public Ring( int x, int y ) throws Exception {
        super( "ring", x, y, 20, 20, 3);
        this.setTag(3);
    } // </Ring()>
    //
    // Update
    //
    @Override
    public void update( double dt, double ts, int frame ) {
        //set_x( get_x() - 2 );
        double vec = -2*ts;
        addVector( vec, 0 );
        animUpdate( frame, ts );
        //if (this.get_x() <= 40) { die(); }

    } // </update()>
    public void animUpdate( int frame, double ts ){
        double gt = frame * ts;
        if ( getX() <= -20 ){ die(); }
        if ( gt % 10 < 1 ) {
            if ( getSprite() == getSprite("ring1.png") )
            { setSprite("ring2.png"); }
            else { setSprite("ring1.png"); }
        }
    } // </animUpdate()>
    @Override
    public void onCollide(Entity e){
        die();
    }

    @Override
    public void die(){
        this.set_state(-1);
    }


} // </Ring>
// </>