package boulderdash;

import boulderdash.helpers.ErrorReporter;
import javafx.application.Application;

/**
 * Spawns the game. This is not the JavaFX application class itself, as Java refuses to start such a class
 * from a plain jar.
 */
public class Game {
    /**
     * @param args Command-line arguments
     */
    public static void main(String[] args) {
        ErrorReporter.install();
        Application.launch(BoulderDashApplication.class, args);
    }
}
