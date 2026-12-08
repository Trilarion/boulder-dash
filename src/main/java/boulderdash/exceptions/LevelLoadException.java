package boulderdash.exceptions;

/**
 * A level does not exist, cannot be read or has invalid content.
 */
public class LevelLoadException extends Exception {
    /**
     * @param message What is wrong
     */
    public LevelLoadException(String message) {
        super(message);
    }

    /**
     * @param message What is wrong
     * @param cause   Underlying error
     */
    public LevelLoadException(String message, Throwable cause) {
        super(message + " (" + cause.getMessage() + ")", cause);
    }
}
