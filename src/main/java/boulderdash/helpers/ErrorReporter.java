package boulderdash.helpers;

import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Makes errors visible: logs them and tells the user.
 */
public final class ErrorReporter {
    private static final System.Logger LOGGER = System.getLogger(ErrorReporter.class.getName());
    private static final AtomicBoolean DIALOG_OPEN = new AtomicBoolean();

    private ErrorReporter() {
    }

    /**
     * Reports every exception that no one else catches, on any thread
     */
    public static void install() {
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> report("Unexpected error", error));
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

        if (GraphicsEnvironment.isHeadless() || !DIALOG_OPEN.compareAndSet(false, true)) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            try {
                String details = error.getClass().getSimpleName() + ": " + error.getMessage();
                JOptionPane.showMessageDialog(null, message + "\n" + details, "Error", JOptionPane.ERROR_MESSAGE);
            } finally {
                DIALOG_OPEN.set(false);
            }
        });
    }
}
