package boulderdash.client.view;

import boulderdash.model.GameResult;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

/**
 * Tells how a game ended.
 */
public final class ResultView extends Stage {
    private static final int X = 300;
    private static final int Y = 300;
    private static final int WIDTH_PIXELS = 250;
    private static final int HEIGHT_PIXELS = 70;

    /**
     * @param result How the game ended
     */
    public ResultView(@NotNull GameResult result) {
        ViewSupport.initialize(this, "End of the game");

        // Creates the view layout
        Label text = new Label(switch (result) {
            case WON -> "You win the game!";
            case ROCKFORD_HIT -> "You lose the game! Try again!";
            case TIME_UP -> "Time is up! Try again!";
        });

        setScene(new Scene(new StackPane(text), WIDTH_PIXELS, HEIGHT_PIXELS));
        setX(X);
        setY(Y);
    }
}
