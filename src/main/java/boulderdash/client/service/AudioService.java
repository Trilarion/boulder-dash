package boulderdash.client.service;

import org.jetbrains.annotations.NotNull;

/**
 * Plays music and sound effects.
 */
public interface AudioService {

    /**
     * Starts the music from the beginning
     */
    void startMusic();

    void stopMusic();

    /**
     * Plays a sound. The same sound can play several times at once.
     *
     * @param sound Sound to play
     */
    void play(@NotNull Sound sound);
}
