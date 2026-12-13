package boulderdash.client.view;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Tells how a game ended.
 */
public final class ResultView extends Stage {
    private static final int X = 300;
    private static final int Y = 300;
    private static final int WIDTH_PIXELS = 250;
    private static final int HEIGHT_PIXELS = 70;

    /**
     * @param won Whether the player won the game
     */
    public ResultView(boolean won) {
        ViewSupport.initialize(this, "End of the game");

        // Creates the view layout
        Label text = new Label(won ? "You win the game!" : "You lose the game! Try again!");

        setScene(new Scene(new StackPane(text), WIDTH_PIXELS, HEIGHT_PIXELS));
        setX(X);
        setY(Y);
    }
}
