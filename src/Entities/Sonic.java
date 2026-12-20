/*
Sonic

Created 13 December, 2026;

*/

//
// Sonic's update method needs to recieve input from the engine.
//

package Entities;

public class Sonic extends Playable {
    //
    // Init
    //

    //
    // Construction
    //
    public Sonic( int x, int y ) throws Exception{
        super("sonic", x, y, 20, 20);
    }
    //
    // Animation
    //
    @Override
    public void animUpdate( int frame, double ts ){ // Animation Update
        switch ( action ){
            case "none" -> { anim_run(frame, ts); } // Running
            case "jump" -> { anim_jump(frame); } // Jumping
            case "roll" -> { anim_jump(frame); } // Running and spinning use the same animation
        }
    } // </animUpdate()>
    public void anim_run( int frame, double ts ){
        if ( (frame * ts)%6 == 0 ){
            if ( sprite == sprites.get("run1.png") ) {
            setSprite("run2.png"); }
            else { setSprite("run1.png"); }
        }
    } // </anim_run()>
    public void anim_jump( int frame ){
        if ( frame % 6 < 1 ){
            if ( getSprite() == getSprite("ball1.png") ){
                setSprite("ball2.png");
            }
            else {
                setSprite("ball1.png");
            }
        }
    } // </anim_jump()>

} // </Sonic>
// </>