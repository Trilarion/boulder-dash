package boulderdash.views;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class WinLoseView extends Stage {
    private static final int X = 300;
    private static final int Y = 300;
    private static final int WIDTH_PIXELS = 250;
    private static final int HEIGHT_PIXELS = 70;

    /**
     * Generate the WinLoseView
     *
     * @param won Whether the player won the game
     */
    public WinLoseView(boolean won) {
        setTitle("END OF THE GAME ! ");
        getIcons().add(AppIcon.load());

        // Creates the view layout
        Label text = new Label(won ? "You win the game!" : "You lose the game! Try again!");

        setScene(new Scene(new StackPane(text), WIDTH_PIXELS, HEIGHT_PIXELS));
        setResizable(false);
        setX(X);
        setY(Y);

        show();
    }
}
