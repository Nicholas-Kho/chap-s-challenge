package nz.ac.wgtn.swen225.lc.renderer;

import java.io.IOException;
import java.net.URL;
import javax.sound.sampled.*;

public class MusicManager {

  private static Clip musicClip;

  public static void start(String fileName) {
    stop();
    try {
      String path = "renderer/sounds/" + fileName;
      URL url = MusicManager.class.getClassLoader().getResource(path);
      if (url == null) {
        throw new IllegalArgumentException("Missing background music: " + path);
      }

      try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(url)) {
        musicClip = AudioSystem.getClip();
        musicClip.open(audioIn);

        if (musicClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
          FloatControl volume = (FloatControl) musicClip.getControl(FloatControl.Type.MASTER_GAIN);
          volume.setValue(-12.0f);
        }

        musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        musicClip.start();
      }
    } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
      System.err.println("[MusicManager] Failed to start music: " + e.getMessage());
    }
  }

  public static void stop() {
    if (musicClip != null) {
      musicClip.stop();
      musicClip.close();
      musicClip = null;
    }
  }
}
