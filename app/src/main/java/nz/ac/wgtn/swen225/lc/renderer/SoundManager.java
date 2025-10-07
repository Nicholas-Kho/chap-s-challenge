package nz.ac.wgtn.swen225.lc.renderer;

import java.io.IOException;
import java.net.URL;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.sound.sampled.*;

/**
 * Utility class for managing and playing short sound effects.
 *
 * <p>Uses the {@link javax.sound.sampled} API to load and play .wav files in the {@code
 * renderer/sounds/} resource directory. Sounds are cached after being loaded to avoid repeated file
 * I/O.
 *
 * <p>Each sound effect is played in its own thread to prevent blocking the UI.
 *
 * @author Laurie Rolfe
 */
public class SoundManager {

  /** Cache storing sound clips by filename. */
  private static final Map<String, Clip> clipCache = new ConcurrentHashMap<>();

  /** Private constructor to prevent instantiation. */
  private SoundManager() {}

  /**
   * Plays a sound effect asynchronously.
   *
   * <p>If the sound is already playing, it will be restarted from the beginning.
   *
   * @param fileName The name of the sound file (e.g., {@code "move.wav"}).
   */
  public static void play(String fileName) {
    Thread t = new Thread(() -> playInternal(fileName), "SoundEffect-" + fileName);
    t.setDaemon(true);
    t.start();
  }

  /**
   * Internal method that handles clip retrieval and playback.
   *
   * @param fileName The sound file to play.
   */
  private static void playInternal(String fileName) {
    try {
      Clip clip = clipCache.computeIfAbsent(fileName, SoundManager::loadClip);

      if (clip.isRunning()) clip.stop();
      clip.setFramePosition(0);
      clip.start();

    } catch (Exception e) {
      System.err.println(
          "[SoundEffects Failed to play sound: " + fileName + " (" + e.getMessage() + ")");
    }
  }

  /**
   * Loads a sound clip from the classpath and prepares it for playback.
   *
   * @param fileName The sound file to load.
   * @return A {@link Clip} ready to be played.
   * @throws RuntimeException If the sound cannot be played.
   */
  private static Clip loadClip(String fileName) {
    String path = "renderer/sounds/" + fileName;
    URL url = SoundManager.class.getClassLoader().getResource(path);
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

  /** Stops all currently playing sound effects. */
  public static void stopAll() {
    clipCache
        .values()
        .forEach(
            c -> {
              if (c.isRunning()) c.stop();
            });
  }

  /**
   * Disposes all loaded sound clips and clears the cache.
   *
   * <p>Should be called when closing the game to release audio resources.
   */
  public static void dispose() {
    clipCache.values().forEach(Clip::close);
    clipCache.clear();
  }
}
