package Entities;

public class Hazard extends Entity {
    //
    // Init
    //

    public Hazard(int x, int y) throws Exception{
        /*
        kind:
        0=spikes
        1=motobug
        */
        String name = "none";
        int w = 20;
        int h = 20;
        int tag = 0;
        double xVec = -2;
        // Mark the kind of hazard as a random int from 0-1.
        int kind = (int) Math.round( Math.random() * 4 );
        switch (kind){
            case 0 -> { // Spikes
                name = "spikes";
                w = 12; h = 18;
                tag = 1;
            }
            case 1 -> { // Two spikes
                name = "spikes2";
                w = 24; h = 18;
                tag = 1;
            }
            case 2 -> { // Motobug
                name = "motobug";
                w = 17;
                h = 16;
                xVec = -1 * ( 2.5 + Math.random() * 2 );
                tag = 2;
            }
            case 3 -> { // Buzz Bomber
                name = "buzzbomber";
                w = 17;
                h = 16;
                xVec = -1 * ( 3.5 + Math.random() * 2 );
                tag = 2;
                y -= 35;
            }
            case 4 -> { // Rocket
                name = "rocket";
                w = 8;
                h = 11;
                xVec = -1 * ( 2.5 + Math.random() );
                tag = 1;
                if ( Math.random() >= 0.5 ){ y -= 30; }
            }
        }
        super( name, x, y, w, h, tag );
        setXVec( xVec );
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
    public void animUpdate(int frame, double dt){
        if ( getName().equals("rocket") ){
            if ( frame % 2 == 0 ){
                if ( getSprite().equals("rocket1.png") ) {
                    setSprite("rocket3.png");
                } else { setSprite("rocket1.png"); }
            }
        }
    }

    @Override
    public void onCollide(Entity e){
        Sonic s = (Sonic) e;
        if ( !"none".equals(s.getAction()) ) { die(); }
        if ( getTag() == 2 ){
            switch ( getName() ){
                case "motobug" -> { setScore(10); }
                case "buzzbomber" -> { setScore(25); }
            }
        }
    }
}
