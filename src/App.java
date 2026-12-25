/*
DinoSonic

Created 12 December, 2026

README:
Doggo said he wanted a Sonic version of the Google Dinosaur game, so fuck it: why not?
*/

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Timer;
import java.util.TimerTask;

public class App {

    public static String readField( BufferedReader rd ) throws IOException {
        String line = rd.readLine();
        String ret = line.substring( line.indexOf('=') + 1 );
        System.out.println(line);
        return ret;
    }
    @SuppressWarnings("ConvertToTryWithResources")
    public static void main( String[] args ) throws Exception {

        System.out.println( "\nApp initialing...\n" );
        int width; int height; int tickrate;
        try{ // Try loading 'settings.txt'
            System.out.println("Reading settings\n");
            BufferedReader rd = new BufferedReader( new FileReader( new File("settings.txt") ) );
            /*
            // DinoSonic settings
            // (If you ever need to restore this file, just delete it. The engine'll auto-generate a new one.)
            width=1280
            height=720
            tickrate=17
            */
            // Skip the first two lines
            rd.readLine();
            rd.readLine();

            width = Integer.parseInt( readField(rd) );
            height = Integer.parseInt( readField(rd) );
            tickrate = (int) Math.round( ( 1d / ( Double.parseDouble( readField(rd) ) ) ) * 1000 );
            System.out.println(tickrate);
            rd.close();
        }
        catch ( Exception e0 ) { // If we can't read it, create a new file and set all values to the default.
            System.out.println( "Could not find 'setting.txt'. Creating..." );
            try (BufferedWriter writer = new BufferedWriter( new FileWriter( new File("settings.txt") ) ) ) {
                width = 1280; height = 720; tickrate = 17;
                writer.write( "// DinoSonic settings\n// (If you ever need to restore this file, just delete it. The engine'll auto-generate a new one.)" );
                writer.write( String.format( "\nwidth=%s", width ) );
                writer.write( String.format( "\nheight=%s", height ) );
                writer.write( String.format( "\ntickrate=%s", tickrate ) );
            }
            System.out.println( "Created 'settings.txt'." );
        }

        System.out.println("\nStarting Engine:");
        Engine engine = new Engine( width, height );
        engine.setVisible();
        System.out.println("Starting 'DinoSonic':");
        
        // https://www.baeldung.com/java-timer-and-timertask
        TimerTask game = new TimerTask() {
            @Override
            public void run() {
                try {
                    engine.update();
                } catch ( Exception e ) { e.printStackTrace(); }
            }
        };

        Timer t = new Timer();
        t.scheduleAtFixedRate(game, 0, tickrate);

    } // </main()>
}// </App>
// </>