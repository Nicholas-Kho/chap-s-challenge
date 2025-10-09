package nz.ac.wgtn.swen225.lc.renderer;

import java.io.IOException;
import java.net.URL;
import javax.sound.sampled.*;

/**
 * Utility class responsible for managing background music playback during gameplay.
 *
 * <p>The {@code MusicManager} supports starting, pausing, resuming, and stopping looping background
 * audio from predefined sound files located in the {@code renderer/sounds/} directory. Audio files
 * must be in a format compatible with {@link AudioSystem}, such as WAV.
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * MusicManager.start("music.wav");
 * ...
 * MusicManager.stop();
 * }</pre>
 *
 * <p>This class ensures that only one music clip plays at a time and handles pause/resume state
 * restoration across the panel lifecycle events.
 *
 * @author Laurie Rolfe
 */
public class MusicManager {

  /** The currently playing background music clip. */
  private static Clip musicClip;

  /** The last playback position (in microseconds) when music was paused. */
  private static long pausePosition = 0;

  /** The currently loaded music file name. */
  private static String currentFile;

  /**
   * Starts playing a background music track.
   *
   * <p>If another track is currently playing, it will be stopped first. The track loops
   * continuously until {@link #stop()} is called or the panel is disposed.
   *
   * @param fileName The name of the music file (e.g., {@code "music.wav"} located in {@code
   *     renderer/sounds/}.
   * @throws IllegalArgumentException If the specified file cannot be found in the resources.
   */
  public static void start(String fileName) {
    stop(); // Stop any existing music before starting a new track.
    currentFile = fileName;
    try {
      String path = "renderer/sounds/" + fileName;
      URL url = MusicManager.class.getClassLoader().getResource(path);
      if (url == null) {
        throw new IllegalArgumentException("Missing background music: " + path);
      }

      try (AudioInputStream audioIn = AudioSystem.getAudioInputStream(url)) {
        musicClip = AudioSystem.getClip();
        musicClip.open(audioIn);

        // Adjust volume (if supported)
        if (musicClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
          FloatControl volume = (FloatControl) musicClip.getControl(FloatControl.Type.MASTER_GAIN);
          volume.setValue(-12.0f);
        }

        musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        musicClip.start();
        pausePosition = 0;
      }
    } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
      System.err.println("[MusicManager] Failed to start music: " + e.getMessage());
    }
  }

  /**
   * Pauses playback of the current music clip.
   *
   * <p>The playback position is remembered so that {@link #resume()} can continue from the same
   * point later.
   */
  public static void pause() {
    if (musicClip != null && musicClip.isRunning()) {
      pausePosition = musicClip.getMicrosecondPosition();
      musicClip.stop();
    }
  }

  /**
   * Resumes playback from the last paused position.
   *
   * <p>If the clip was closed or missing, it will reload the last played file.
   */
  public static void resume() {
    if (musicClip != null && !musicClip.isRunning()) {
      musicClip.setMicrosecondPosition(pausePosition);
      musicClip.start();
    } else if (musicClip == null && currentFile != null) {
      start(currentFile);
      if (musicClip != null) {
        musicClip.setMicrosecondPosition(pausePosition);
        musicClip.start();
      }
    }
  }

  /**
   * Stops any currently playing background music.
   *
   * <p>This method closes and releases the audio clip to free system resources. It is safe to call
   * this method even if no music is playing.
   */
  public static void stop() {
    if (musicClip != null) {
      musicClip.stop();
      musicClip.close();
      musicClip = null;
    }
  }
}
