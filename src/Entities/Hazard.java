package Entities;

public class Hazard extends Entity {
    //
    // Init
    //
    private int kind; // Which kind of hazard it is.
    private int speed = 2;

    public Hazard(int x, int y) throws Exception{
        /*
        kind:
        0=spikes
        1=motobug
        */
        super("hazard", x, y, 10, 20, 0);

        // Mark the kind of hazard as a random int from 0-1.
        this.kind = (int) Math.round( Math.random() );
        switch (kind){
            case 0 -> { setTag(1); setSprite("spikes.png"); }
            case 1 -> { setTag(2); setSprite("motobug.png"); speed += Math.random() * 2; }
        }
    }

    //
    // Update
    @Override
    public void update(double dt, double ts, int frame){
        addVector(-speed * ts, 0);
        if ( getX() < -30){ die(); }
    }

    @Override
    public void onCollide(Entity e){
        Sonic s = (Sonic) e;
        if (!"none".equals(s.getAction())){die();}
        die();
    }
}
