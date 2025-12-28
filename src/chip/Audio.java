package chip;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;
public class Audio
{
    public static void playSound(String file)
    {
        try
        {
            Clip clip = AudioSystem.getClip();
            AudioInputStream audioInput =AudioSystem.getAudioInputStream(new File(file));
            clip.open(audioInput);
            clip.start();
        } catch(Exception e)
        {
            System.err.println("Failed to play Audio File" + e.getMessage());
        }
    }
}
