/*
DinoSonic

Created 12 December, 2026

README:
Doggo said he wanted a Sonic version of the Google Dinosaur game, so fuck it: why not?
*/

import java.util.Timer;
import java.util.TimerTask;

public class App {
    public static void main( String[] args ) throws Exception {
        System.out.println("Starting DinoSonic:");
        Engine engine = new Engine( 1280, 720, 62.5 );
        engine.setVisible();
        engine.newGame();
        engine.setGameState(0);
        System.out.println("Starting 'DinoSonic':");
        //engine.gameLoop();
        
        // Running the loop as a TimerTask now.
        // https://www.baeldung.com/java-timer-and-timertask
        TimerTask game = new TimerTask() {
            @Override
            public void run() {
                try{
                engine.update();
                //System.out.println(1d/( engine.getDtDouble() * 10d  ) );

                } catch (Exception e){ engine.quit(); }
            }
        };

        Timer t = new Timer();
        t.scheduleAtFixedRate(game, 0, 16); // Timer doesn't take nanoseconds, so the framerate is actually 62.5

    } // </main()>
}// </App>
// </>