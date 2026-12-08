package boulderdash.helpers;

import boulderdash.bridges.SoundJLayerBridge;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Objects;

/**
 * Manages audio
 */
public class AudioLoadHelper {

    private SoundJLayerBridge musicToPlay;
    private HashMap<String, byte[]> preloadedSounds;

    public AudioLoadHelper() {
        preloadSounds();
    }

    /**
     * Gets music storage path
     *
     * @param musicId Music identifier
     * @return Music path, with file extension
     */
    private static @Nullable InputStream getMusicPathInAudioStore(String musicId) {
        return AudioLoadHelper.class.getResourceAsStream("/audio/music/" + musicId + ".mp3");
    }

    /**
     * Starts game music
     *
     * @param musicId Music identifier
     */
    public void startMusic(String musicId) {
        if (musicToPlay != null) {
            stopMusic();
        }

        musicToPlay = new SoundJLayerBridge(getMusicPathInAudioStore(musicId));
        musicToPlay.play();
    }

    /**
     * Stops game music
     */
    public void stopMusic() {
        musicToPlay.stop();
    }

    /**
     * Preloads available sounds
     */
    private void preloadSounds() {
        String[] sounds = {"coin", "die", "new", "touch"};
        preloadedSounds = new HashMap<>();

        for (String sound : sounds) {
            try (InputStream inputStream = AudioLoadHelper.class.getResourceAsStream("/audio/sounds/" + sound + ".mp3")) { // TODO better path handling
                Objects.requireNonNull(inputStream, "Sound not found > " + sound);
                preloadedSounds.put(sound, inputStream.readAllBytes());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
    }

    /**
     * Plays a sound
     *
     * @param soundId Sound identifier
     */
    public void playSound(String soundId) {
        // playback closes its stream, so every call needs a new one
        new SoundJLayerBridge(new ByteArrayInputStream(preloadedSounds.get(soundId))).play();
    }
}
