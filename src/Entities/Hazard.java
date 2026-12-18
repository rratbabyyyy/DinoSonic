package Entities;

public class Hazard extends Entity {
    //
    // Init
    //
    //private static BufferedImage[] sprites = { ImageIO.read( new File( "resources/sprites/hazard/motobug" ) ) };

    private int speed = 2;

    public Hazard(int x, int y) throws Exception{
        String[] spritenames = {"motobug", "spikes"};
        super("hazard", spritenames, x, y, 10, 20);
        set_sprite( (int) Math.round( Math.random() ) );
        switch (get_spriteid()){
            case 0 -> { setTag(2); speed += Math.random()*2; }
            case 1 -> { setTag(1); }
        }
    }

    //
    // Update
    @Override
    public void update(double dt, double ts, int frame){
        addVector(-speed * ts, 0);
        if (get_x() < -30){ die(); }
    }

    @Override
    public void onCollide(Entity e){
        Sonic s = (Sonic) e;
        if (!"none".equals(s.getAction())){die();}
        die();
    }
}
