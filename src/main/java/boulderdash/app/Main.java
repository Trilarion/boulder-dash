package boulderdash.app;

import boulderdash.client.service.ErrorReporter;
import javafx.application.Application;

/**
 * Starts the game. This is not the JavaFX application class itself, as Java refuses to start such a class
 * from a plain jar.
 */
public final class Main {
    /**
     * @param args Command-line arguments
     */
    public static void main(String[] args) {
        ErrorReporter.install();
        Application.launch(BoulderDashApplication.class, args);
    }
}
