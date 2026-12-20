package Entities;

public class Hazard extends Entity {
    //
    // Init
    //
    private int kind; // Which kind of hazard it is.

    public Hazard(int x, int y) throws Exception{
        /*
        kind:
        0=spikes
        1=motobug
        */
        super("hazard", x, y, 10, 20, 0);
        double speed = 2;
        // Mark the kind of hazard as a random int from 0-1.
        this.kind = (int) Math.round( Math.random() );
        switch (kind){
            case 0 -> { setTag(1); setSprite("spikes2.png"); setXVec(-speed); }
            case 1 -> { setTag(2); setSprite("motobug.png"); setXVec(-1* ( speed + Math.round( Math.random() * 2 ) ) ); }
        }
    }

    //
    // Update
    /*
    @Override
    public void update(int frame, double dt, double xVec, double yVec){
        super.update(frame, dt, xVec, yVec);
    }
    */
    @Override
    public void animUpdate(int frame, double dt){}

    @Override
    public void onCollide(Entity e){
        Sonic s = (Sonic) e;
        if ( !"none".equals(s.getAction()) ) { die(); }
    }
}
