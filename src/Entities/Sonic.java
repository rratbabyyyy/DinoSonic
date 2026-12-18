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
    // state: 0=running; 1=jumping; 2=spinning; 3=dead;
    //private int w, h;
    private int rings;

    private double deltaY;
    private boolean godmode;

    //
    // Construction
    //
    public Sonic( int x, int y ) throws Exception{
        String[] spritenames = new String[] { "sonic_run1", "sonic_run2", "sonic_ball1", "sonic_ball2" };
        super("sonic", spritenames, x, y, 20, 20);
        this.setTag(0);
        godmode = false;
    }

    //
    // Update
    //
    @Override
    public void update( double dt, double ts, int frame ){ //
        checkCollide();
        tryAction();
        animUpdate(frame, ts);
    } // </update()>
    //
    // Animation
    //
    public void animUpdate( int frame, double ts ){ // Animation Update
        int gt = frame * (int)ts;
        switch ( getAction() ){
            case "none" -> { anim_run(gt); } // Running
            case "jump" -> { anim_jump(gt); } // Jumping
            case "duck" -> { anim_jump(gt); } // Running and spinning use the same animation
        }
    } // </animUpdate()>
    public void anim_run( double gt ){
        if (gt % 6 < 1 ){
            if ( get_spriteid() == 1 ){ set_sprite(0); }
            else { set_sprite(1); }
        }
    } // </anim_run()>
    public void anim_jump( double gt ){
        if ( gt % 6 < 1 ){
            if ( get_spriteid() == 2 ){ set_sprite(3); }
            else { set_sprite(2); }
        }
    } // </anim_jump()>

    @Override
    public void onCollide(Entity e){
        switch (e.getTag()){
            case 1 -> { die(); }
            case 2 -> {
                addRings(1);
                if (getAction().equals("none")) {die(); }
                else {
                    if (getAction().equals("jump")){deltaY = 0.45;}
                }
            }
            case 3 -> { addRings(1); }
        }
        e.onCollide(this);
    }
    @Override
    public void die(){ if (godmode == false) { set_state(-1);} }
    public void hit(){
        if (getRings() == 0){ die(); }
        else {setRings(0);}
    }

    //
    public void checkCollide(){
        // Checks through the list of entities to see if any are overlapping with the player.
        //
        // Collision Tags:
        // 0=no-collide; 1=hazard; 2=enemy; 3=item;
        for (Entity e: getEnts()){
            if (e.getTag()==0) { continue; }
            //System.out.println(e);
            if ( e.getBounds().intersects( getBounds() ) ){ onCollide(e); }
        }
    }
    @Override
    public void jump(){
        deltaY += 0.25;
        //System.out.println("jumpin");
        addVector(0, -4.5+deltaY );

        // Cancel conditions
        if ( get_y() >= 66 ){ actionCancel(); set_y(66); deltaY = 0; }
    }

    //
    // KeyListener Methods
    //

    //
    // Access/Mutate
    //
    public int getRings() {return rings;}
    public void setRings(int rings) {this.rings = rings;}
    public void addRings(int rings) {this.rings += rings;}

    public void setGodMode( boolean b ){ godmode = b; }

} // </Sonic>
// </>