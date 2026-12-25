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
    // Construction
    //
    public Sonic( int x, int y ) throws Exception{
        super("sonic", x, y, 20, 20);
    }
    //
    // Animation
    //
    @Override
    public void animUpdate( int frame ){ // Animation Update
        switch ( action ){
            case "none" -> { animToggle( "run1.png", "run2.png", 6, frame ); } // Running
            case "jump" -> { animToggle( "ball1.png", "ball2.png", 6, frame ); } // Jumping
            case "roll" -> { animToggle( "ball1.png", "ball2.png", 6, frame ); } // Rolling; same animation as the jump
        }
    }

} // </Sonic>
// </>