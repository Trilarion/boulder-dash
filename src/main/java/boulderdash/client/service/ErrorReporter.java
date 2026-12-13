package boulderdash.client.service;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Makes errors visible: logs them and tells the user.
 */
public final class ErrorReporter {
    private static final System.Logger LOGGER = System.getLogger(ErrorReporter.class.getName());
    private static final AtomicBoolean DIALOG_OPEN = new AtomicBoolean();
    private static volatile boolean dialogsEnabled;

    private ErrorReporter() {
    }

    /**
     * Reports every exception that no one else catches, on any thread
     */
    public static void install() {
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> report("Unexpected error", error));
    }

    /**
     * Shows errors in dialogs from now on. Needs a running JavaFX application, before that errors are only logged.
     */
    public static void enableDialogs() {
        dialogsEnabled = true;
    }

    /**
     * Logs the error and shows it in a dialog. While a dialog is open, further errors are only logged,
     * so that a repeating error does not stack up dialogs.
     *
     * @param message What went wrong
     * @param error   Cause
     */
    public static void report(@NotNull String message, @NotNull Throwable error) {
        LOGGER.log(System.Logger.Level.ERROR, message, error);

        if (!dialogsEnabled || !DIALOG_OPEN.compareAndSet(false, true)) {
            return;
        }

        // also when already on the JavaFX thread, as no dialog can be opened during an animation tick
        Platform.runLater(() -> {
            try {
                Alert alert = new Alert(Alert.AlertType.ERROR, error.getClass().getSimpleName() + ": " + error.getMessage());
                alert.setTitle("Error");
                alert.setHeaderText(message);
                alert.showAndWait();
            } finally {
                DIALOG_OPEN.set(false);
            }
        });
    }
}
