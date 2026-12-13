package boulderdash.client.service;

import javafx.scene.control.Alert;
import javafx.stage.Window;
import org.jetbrains.annotations.NotNull;

/**
 * Shows messages in JavaFX dialogs, which belong to the window the user works with.
 */
public final class FxDialogService implements DialogService {

    @Override
    public void showInfo(@NotNull String message) {
        show("Info", message);
    }

    @Override
    public void showWarning(@NotNull String message) {
        show("Error", message);
    }

    @Override
    public void showError(@NotNull String message, @NotNull Throwable error) {
        ErrorReporter.report(message, error);
    }

    private static void show(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        Window.getWindows().stream().filter(Window::isFocused).findFirst().ifPresent(alert::initOwner);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}
