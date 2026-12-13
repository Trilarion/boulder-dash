package boulderdash.client.service;

import org.jetbrains.annotations.NotNull;

/**
 * The sound effects of the game.
 */
public enum Sound {
    COIN("coin"),
    DIE("die"),
    NEW("new"),
    TOUCH("touch");

    private final String fileName;

    Sound(String fileName) {
        this.fileName = fileName;
    }

    /**
     * @return Name of the audio file, without extension
     */
    public @NotNull String fileName() {
        return fileName;
    }
}
