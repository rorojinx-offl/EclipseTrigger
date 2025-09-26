package system;

import javax.sound.sampled.*;
import java.io.File;
import java.io.IOException;

/** This class provides methods to play and manage background music using Java's {@link javax.sound.sampled} package.
 * <br><br>
 * This class' functionality is to:
 * <ul>
 *     <li>Play audio files in a continuous loop as background music.</li>
 *     <li>Stop and clean up background music resources when no longer needed.</li>
 * </ul>*/
public class AudioService {
    /** Plays an audio file as background music in a continuous loop.
     * @param filePath The filepath of the audio file to be played; the file type (defined by either its metadata
     * header or magic number hex value and NOT it's file extension) should be supported by {@link AudioSystem}.
     *
     * @return A {@link Clip} reference representing the audio track being played.
     * @throws IllegalArgumentException if the provided filepath is empty or invalid.*/
    public Clip playBackgroundMusic(String filePath){
        Clip bgMusic = null; //Initialise this to be empty

        if(filePath == null || filePath.isEmpty()){
            throw new IllegalArgumentException("Invalid file path provided!");
        }

        try{
            //Obtain an audio input stream from the provided file
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(new File(filePath));

            //Get a Clip instance and load the audio stream into it
            bgMusic = AudioSystem.getClip();
            bgMusic.open(audioStream);

            bgMusic.loop(Clip.LOOP_CONTINUOUSLY); //Set audio to loop continuously
            bgMusic.start(); //Start playback
        }
        catch(UnsupportedAudioFileException | IOException | LineUnavailableException e){
            e.printStackTrace(); //Catch and log any errors during playback setup
        }

        return bgMusic;
    }

    /** Stops the background music and releases associated audio resources.
     * @param bgMusic A {@link Clip} instance representing the background music playback.*/
    public void stopBackgroundMusic(Clip bgMusic){
        //Check if the Clip instance is valid and currently playing
        if(bgMusic != null && bgMusic.isRunning()){
            bgMusic.stop(); //Stop playing
            bgMusic.close(); //Release the clip's resources
        }
    }
}
