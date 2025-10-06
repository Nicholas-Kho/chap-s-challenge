package nz.ac.wgtn.swen225.lc.renderer;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.sound.sampled.*;

public class SoundEffects {

  private static final Map<String, Clip> clipCache = new ConcurrentHashMap<>();

  private SoundEffects() {}

  public static void play(String fileName) {
    new Thread(() -> playInternal(fileName), "SoundEffect-" + fileName).start();
  }

  private static void playInternal(String fileName) {
    try {
      Clip clip = clipCache.computeIfAbsent(fileName, SoundEffects::loadClip);

      if (clip.isRunning()) clip.stop();
      clip.setFramePosition(0);
      clip.start();

    } catch (Exception e) {
      System.err.println(
          "[SoundEffects Failed to play sound: " + fileName + " (" + e.getMessage() + ")");
    }
  }

  private static Clip loadClip(String fileName) {
    String path = "renderer/sounds/" + fileName;
    URL url = SoundEffects.class.getClassLoader().getResource(path);
    if (url == null) {
      throw new IllegalArgumentException("Missing sound resource: " + path);
    }

    try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(url)) {
      Clip clip = AudioSystem.getClip();
      clip.open(audioIn);
      return clip;
    } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
      throw new RuntimeException("Error loading sound: " + path, e);
    }
  }

  public static void stopAll() {
    clipCache
        .values()
        .forEach(
            c -> {
              if (c.isRunning()) c.stop();
            });
  }

  public static void dispose() {
    clipCache.values().forEach(Clip::close);
    clipCache.clear();
  }
}
