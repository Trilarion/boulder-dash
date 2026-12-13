package boulderdash.ui;

import boulderdash.views.WinLoseView;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import org.jetbrains.annotations.NotNull;

public final class UIHelper {

    private UIHelper() {
    }

    /**
     * Set the view to inform the user that he won
     */
    public static void displayWin() {
        new WinLoseView(true);
    }

    /**
     * Set the view to inform the user that he is not good at this game
     */
    public static void displayLose() {
        new WinLoseView(false);
    }

    /**
     * Shows a message and waits until the user has closed it
     *
     * @param owner   Window the message belongs to
     * @param title   Title of the dialog
     * @param message Message
     */
    public static void showMessage(@NotNull Stage owner, String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.initOwner(owner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * Creates a button
     *
     * @param name   Text on the button
     * @param action What the button does
     * @return Created button
     */
    public static @NotNull Button createButton(String name, @NotNull Runnable action) {
        Button button = new Button(name);
        button.setOnAction(e -> action.run());
        return button;
    }

    /**
     * Makes closing the window end the application
     *
     * @param stage Main window
     */
    public static void exitOnClose(@NotNull Stage stage) {
        stage.setOnCloseRequest(e -> Platform.exit());
    }
}
