package boulderdash.client.service;

import boulderdash.model.GameResult;
import boulderdash.model.InvalidLevelException;
import boulderdash.storage.LevelLoadException;
import org.jetbrains.annotations.NotNull;

/**
 * Switches between the windows of the application.
 */
public interface Navigator {

    void showMenu();

    /**
     * Starts a game. If it fails, the current window stays open.
     *
     * @param levelId Level identifier
     * @throws LevelLoadException    if the level cannot be loaded
     * @throws InvalidLevelException if the level cannot be played
     */
    void showGame(@NotNull String levelId) throws LevelLoadException, InvalidLevelException;

    /**
     * Opens the editor with a new level
     */
    void showEditor();

    /**
     * Opens the user manual in an additional window. If it is already open, only the page changes.
     *
     * @param page Page to show
     */
    void showHelp(@NotNull HelpPage page);

    /**
     * Opens the result of a game in an additional window
     *
     * @param result How the game ended
     */
    void showResult(@NotNull GameResult result);

    /**
     * Ends the application
     */
    void quit();
}
