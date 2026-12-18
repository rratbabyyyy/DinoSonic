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
    static final int spacebar = 32, down = 40;
    //static final int s = down, w = spacebar;

    private KeyEvent k;

    private double activeFrames;

    private String action = "none";
    
    //
    // Construction
    public Playable( String name, String[] spritenames, int x, int y, int w, int h) throws Exception{
        super(name, spritenames, x, y, w, h);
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
        */
        //System.out.println( k.getKeyCode() );
        //if (activeFrames > 0){ return; }
        if (action.equals("none")){
            switch (k.getKeyCode()) {
                case spacebar -> { action = "jump"; }
                case down -> { action = "duck"; }
            }
        }
    }
    @Override
    public void keyReleased(KeyEvent k){
        if (action.equals("jump")) {return;}
        setAction("none");
    }
    @Override
    public void keyTyped(KeyEvent k){}

    //
    // Action Methods
    public void tryAction(){
        switch (action) {
            case "jump" -> { jump(); }
            case "duck" -> { setActiveFrames(15); } // Not in the game yet lmao
        }
    }
    public void jump(){}

    //
    // Access/Mutate
    public KeyEvent getKey() { return k; }

    public String getAction() {return action;}
    public void setAction(String action) {this.action = action;}

    public double getActiveFrames() { return activeFrames; }
    public void changeActiveFrames() { if (activeFrames > 0) { activeFrames--; } }
    public void setActiveFrames(double f) {this.activeFrames = f;}
    public void actionCancel() { activeFrames = 0; action = "none"; }

} // </Playable>
// </>