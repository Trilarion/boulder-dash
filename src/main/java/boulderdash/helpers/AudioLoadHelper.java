package boulderdash.helpers;

import boulderdash.bridges.SoundJLayerBridge;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Manages audio
 */
public class AudioLoadHelper {

    public static final String GAME_MUSIC = "game";

    private static final String MUSIC_DIRECTORY = "/audio/music/";
    private static final String SOUND_DIRECTORY = "/audio/sounds/";
    private static final String FILE_EXTENSION = ".mp3";

    private SoundJLayerBridge musicToPlay;
    private final Map<Sound, byte[]> preloadedSounds = new EnumMap<>(Sound.class);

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
        return AudioLoadHelper.class.getResourceAsStream(MUSIC_DIRECTORY + musicId + FILE_EXTENSION);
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
        for (Sound sound : Sound.values()) {
            try (InputStream inputStream = AudioLoadHelper.class.getResourceAsStream(SOUND_DIRECTORY + sound.fileName() + FILE_EXTENSION)) {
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
     * @param sound Sound to play
     */
    public void playSound(Sound sound) {
        // playback closes its stream, so every call needs a new one
        new SoundJLayerBridge(new ByteArrayInputStream(preloadedSounds.get(sound))).play();
    }
}
