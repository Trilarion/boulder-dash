package boulderdash.model;

/**
 * A level lacks something that is needed to play it.
 */
public class InvalidLevelException extends Exception {
    /**
     * @param message What is missing
     */
    public InvalidLevelException(String message) {
        super(message);
    }
}
