package boulderdash.client.service;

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
     * Opens the help of the editor in an additional window
     */
    void showHelp();

    /**
     * Opens the result of a game in an additional window
     *
     * @param won Whether the player won the game
     */
    void showResult(boolean won);

    /**
     * Ends the application
     */
    void quit();
}
