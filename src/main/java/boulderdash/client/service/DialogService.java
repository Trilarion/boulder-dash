package boulderdash.client.service;

import org.jetbrains.annotations.NotNull;

/**
 * Tells the user something.
 */
public interface DialogService {

    /**
     * Shows a message and waits until the user has closed it
     *
     * @param message Message
     */
    void showInfo(@NotNull String message);

    /**
     * Shows that something has to be changed first, and waits until the user has closed the message
     *
     * @param message Message
     */
    void showWarning(@NotNull String message);

    /**
     * Logs an error and shows it. Does not wait.
     *
     * @param message What went wrong
     * @param error   Cause
     */
    void showError(@NotNull String message, @NotNull Throwable error);
}
