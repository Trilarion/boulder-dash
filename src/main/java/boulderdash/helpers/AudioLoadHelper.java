package boulderdash.helpers;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Manages audio. Sound is not essential: if it cannot be played, this is logged and the game goes on without it.
 */
public class AudioLoadHelper {

    public static final String GAME_MUSIC = "game";

    private static final System.Logger LOGGER = System.getLogger(AudioLoadHelper.class.getName());
    private static final String MUSIC_DIRECTORY = "/audio/music/";
    private static final String SOUND_DIRECTORY = "/audio/sounds/";
    private static final String FILE_EXTENSION = ".mp3";

    // has to be referenced while it plays, otherwise it can be garbage collected, which ends the music
    private @Nullable MediaPlayer musicPlayer;
    private final Map<Sound, AudioClip> preloadedSounds = new EnumMap<>(Sound.class);

    public AudioLoadHelper() {
        preloadSounds();
    }

    /**
     * Gets the location of an audio file
     *
     * @param path Path in the resources
     * @return Location as a URL
     */
    private static @NotNull String getAudioUrl(String path) {
        return Objects.requireNonNull(AudioLoadHelper.class.getResource(path), "Audio not found > " + path).toExternalForm();
    }

    /**
     * Starts game music
     *
     * @param musicId Music identifier
     */
    public void startMusic(String musicId) {
        stopMusic();

        String url = getAudioUrl(MUSIC_DIRECTORY + musicId + FILE_EXTENSION);
        try {
            MediaPlayer player = new MediaPlayer(new Media(url));
            player.setOnError(() -> logFailure(player.getError()));
            player.play();
            musicPlayer = player;
        } catch (RuntimeException | LinkageError e) {
            logFailure(e);
        }
    }

    /**
     * Stops game music
     */
    public void stopMusic() {
        if (musicPlayer != null) {
            musicPlayer.dispose();
            musicPlayer = null;
        }
    }

    /**
     * Preloads available sounds
     */
    private void preloadSounds() {
        for (Sound sound : Sound.values()) {
            String url = getAudioUrl(SOUND_DIRECTORY + sound.fileName() + FILE_EXTENSION);
            try {
                preloadedSounds.put(sound, new AudioClip(url));
            } catch (RuntimeException | LinkageError e) {
                logFailure(e);
            }
        }
    }

    /**
     * Plays a sound. The same sound can play several times at once.
     *
     * @param sound Sound to play
     */
    public void playSound(Sound sound) {
        AudioClip clip = preloadedSounds.get(sound);
        if (clip != null) {
            clip.play();
        }
    }

    /**
     * Logs that audio does not work. A linkage error means that a native library is missing.
     */
    private static void logFailure(Throwable error) {
        LOGGER.log(System.Logger.Level.WARNING, "Sound could not be played", error);
    }
}
