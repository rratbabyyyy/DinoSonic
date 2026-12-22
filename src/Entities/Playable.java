/*
Playable

Created 16 December, 2026

README:
An abstract class representing an entity that can respond to user input.
*/

package Entities;

import java.awt.event.*;

abstract public class Playable extends Entity implements KeyListener {
    //
    // Init
    public boolean spacebar = false;
    public boolean down = false;

    public boolean w, a, s, d;

    protected String action = "none";

    private int rings;
    protected int frame;

    private boolean godmode;

    private double jumpHeight;
    private double gravity;
    private final double jextra;

    private boolean grounded;

    //private double xVel;
    
    //
    // Construction
    public Playable( String name, int x, int y, int w, int h) throws Exception{
        super(name, x, y, w, h, 0);
        jumpHeight = -3.3;
        jextra = -0.09;
        gravity = 0.25;
        godmode = false;
        //xVel = 0;
    }
    //
    // Entity Overrides
    @Override
    public void update(int frame, double ts){
        // System.out.format( "Frame %s, Position(%s, %s), Vector(%s, %s)\n", frame, getX(), getY(), getXVec(), getYVec() );
        this.frame = frame;
        checkCollide();
        checkAction();

        /*
        // Remember to comment this out for release
        if (a) { xVel = -1; }
        if (d) {xVel = 1; }
        setXVec( 2*xVel );
        */

        super.update(frame, 1);
    }
    
    @Override
    public void onCollide(Entity e){
        switch ( e.getTag() ){
            case 1 -> { die(); } // Hazard
            case 2 -> { // Enemy
                if ( action.equals("none") ){ die(); } // If doing nothing, die
                else { if ( action.equals("jump") ){
                    setYVec( -1* Math.abs( getYVec() ) );
                    addYVec( -2 );
                    //setYVec(jumpHeight);
                }
            }
            }
            case 3 -> { // Item
                switch ( e.getName() ){
                    case "ring" -> { addRings(1); }
                    case "emerald" -> { addRings(50); }
                }
            }
        }
        e.onCollide( this );
    }
    @Override
    public void die(){ if (godmode == false) { setState(-1);} }
    public void hit(){
        if (getRings() == 0){ die(); }
        else {setRings(0);}
    }

    public void checkCollide(){
        // Checks through the list of entities to see if any are overlapping with the player.
        //
        if ( getY() >= 66 ){
            grounded = true;
            setY(66);
            setYVec(0);
            if (action.equals("jump")){ actionCancel(); }
        } else {
            grounded = false;
            addYVec(gravity);
            if (spacebar) { addYVec(jextra); }
        }
        // Collision Tags:
        // 0=no-collide; 1=hazard; 2=enemy; 3=item;
        for (Entity e: getEnts()){
            if (e.getTag()==0) { continue; }
            //System.out.println(e);
            if ( e.getBounds().intersects( getBounds() ) ){ onCollide(e); }
        }
    }

    //
    // Action Methods
    public void checkAction(){
        if (spacebar) {
            if (grounded){
                action = "jump";
                jump();
            }
        }
        else if (down){
            if (!grounded) {
                addYVec(gravity*2.5);
            }
            else { action = "roll"; }
        }
    }

    public void actionCancel() {
        action = "none";
        setXVec(0);
        setYVec(0);
    }

    public void jump(){
        addYVec(jumpHeight);
    }

    public void roll(){
    }

    //
    // KeyListener Methods
    @Override
    public void keyPressed(KeyEvent k){
        /*
        Key Codes:
        spacebar=32
        down=40
        s=83
        r=32

        w=87; a=65; s=83; d=68;
        */
        switch (k.getKeyCode()) {
            case 32 -> { spacebar = true; }
            case 40 -> { down = true; }

            case 68 -> { d = true; }
            case 65 -> { a = true; }
        }
    }
    @Override
    public void keyReleased(KeyEvent k){
        switch ( k.getKeyCode() ){
            case 32 -> { spacebar = false; }
            case 40 -> { down = false; }

            //case 68 -> { d = false; xVel = 1; }
            //case 65 -> { a = false; xVel = -1; }
        }
    }
    @Override
    public void keyTyped(KeyEvent k){}
    //

    //
    // Access/Mutate
    public int getRings() { return rings; }
    public void setRings(int rings) {this.rings = rings;}
    public void addRings(int rings) {this.rings += rings;}

    public void setGodMode( boolean b ){ godmode = b; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public void setJumpHeight( double j ) { jumpHeight = j; }
    public double getJumpHeight() { return jumpHeight; }

    public void setGravity( double g ) { gravity = g; }
    public double getGravity() { return gravity; }

} // </Playable>
// </>